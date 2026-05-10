package com.shopeasy.service;

import com.shopeasy.model.CartItem;
import com.shopeasy.model.Order;
import com.shopeasy.model.OrderItem;
import com.shopeasy.repository.OrderRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;

    // ── PLACE ORDER ──
    @Transactional
    public Order placeOrder(Order order, HttpSession session) {
        List<CartItem> cartItems = cartService.getCart(session);

        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        // Convert cart items to order items
        List<OrderItem> orderItems = cartItems.stream()
                .map(cartItem -> OrderItem.builder()
                        .productId(cartItem.getProductId())
                        .productName(cartItem.getProductName())
                        .price(cartItem.getPrice())
                        .quantity(cartItem.getQuantity())
                        .imageUrl(cartItem.getImageUrl())
                        .order(order)
                        .build())
                .collect(Collectors.toList());

        // Calculate total
        double subtotal = cartItems.stream()
                .mapToDouble(CartItem::getItemTotal)
                .sum();

        double shippingCost = 0.0;
        if ("EXPRESS".equalsIgnoreCase(order.getShippingMethod())) {
            shippingCost = 150.0;
        }
        order.setShippingCost(shippingCost);

        double discountAmount = 0.0;
        if ("WELCOME10".equalsIgnoreCase(order.getPromoCode())) {
            discountAmount = subtotal * 0.10;
        } else if ("FREESHIP".equalsIgnoreCase(order.getPromoCode())) {
            discountAmount = shippingCost;
        }
        order.setDiscountAmount(discountAmount);

        double total = subtotal + shippingCost - discountAmount;
        if (total < 0) total = 0;

        order.setItems(orderItems);
        order.setTotalAmount(total);
        order.setStatus(Order.OrderStatus.PENDING);

        Order savedOrder = orderRepository.save(order);

        // Clear the cart after successful order
        cartService.clearCart(session);

        return savedOrder;
    }

    // ── GET ALL ORDERS (Admin) ──
    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByOrderedAtDesc();
    }

    // ── GET ORDER BY ID ──
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    // ── UPDATE ORDER STATUS (Admin) ──
    @Transactional
    public Order updateStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        order.setStatus(status);
        return orderRepository.save(order);
    }

    // ── GET ORDERS BY EMAIL ──
    public List<Order> getOrdersByEmail(String email) {
        return orderRepository.findByCustomerEmailOrderByOrderedAtDesc(email);
    }

    // ── COUNT ──
    public long getOrderCount() {
        return orderRepository.count();
    }

    // ── TOTAL REVENUE ──
    public double getTotalRevenue() {
        return orderRepository.findAll().stream()
                .mapToDouble(Order::getTotalAmount)
                .sum();
    }
}
