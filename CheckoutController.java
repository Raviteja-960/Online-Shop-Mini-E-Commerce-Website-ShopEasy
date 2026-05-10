package com.shopeasy.controller;

import com.shopeasy.model.CartItem;
import com.shopeasy.model.Order;
import com.shopeasy.service.CartService;
import com.shopeasy.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.security.Principal;
import com.shopeasy.service.UserService;
import com.shopeasy.model.User;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.util.HashMap;

@Controller
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;

    // ── CHECKOUT PAGE ──
    @GetMapping
    public String checkoutPage(Model model, HttpSession session, Principal principal) {
        List<CartItem> cart = cartService.getCart(session);

        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        Order order = new Order();
        if (principal != null) {
            try {
                User user = userService.getUserByEmail(principal.getName());
                order.setCustomerName(user.getUsername());
                order.setCustomerEmail(user.getEmail());
                order.setCustomerPhone(user.getPhone());
                order.setAddress(user.getAddress());
                order.setCity(user.getCity());
                order.setPincode(user.getPincode());
            } catch (Exception e) {
                // Ignore if user not found or error
            }
        }

        model.addAttribute("cartItems", cart);
        model.addAttribute("cartTotal", cartService.getCartTotal(session));
        model.addAttribute("cartCount", cartService.getCartCount(session));
        model.addAttribute("order", order);
        return "checkout";
    }

    // ── PLACE ORDER ──
    @PostMapping("/place-order")
    public String placeOrder(@Valid @ModelAttribute("order") Order order,
                             BindingResult bindingResult,
                             @RequestParam("paymentMethod") String paymentMethod,
                             @RequestParam(value = "saveAddress", required = false) boolean saveAddress,
                             Principal principal,
                             HttpSession session,
                             Model model) {

        List<CartItem> cart = cartService.getCart(session);

        // Re-populate model on validation errors
        if (bindingResult.hasErrors()) {
            model.addAttribute("cartItems", cart);
            model.addAttribute("cartTotal", cartService.getCartTotal(session));
            model.addAttribute("cartCount", cartService.getCartCount(session));
            return "checkout";
        }

        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        // Map payment method string to enum
        try {
            order.setPaymentMethod(Order.PaymentMethod.valueOf(paymentMethod.toUpperCase()));
        } catch (IllegalArgumentException e) {
            order.setPaymentMethod(Order.PaymentMethod.COD);
        }

        Order savedOrder = orderService.placeOrder(order, session);

        if (saveAddress && principal != null) {
            userService.updateUserAddress(principal.getName(), order);
        }

        return "redirect:/checkout/success/" + savedOrder.getId();
    }

    // ── VALIDATE PROMO CODE ──
    @PostMapping("/validate-promo")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> validatePromo(@RequestParam("code") String code, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        double cartTotal = cartService.getCartTotal(session);
        
        if ("WELCOME10".equalsIgnoreCase(code)) {
            response.put("valid", true);
            response.put("type", "PERCENTAGE");
            response.put("value", 10);
            response.put("message", "10% off applied!");
        } else if ("FREESHIP".equalsIgnoreCase(code)) {
            response.put("valid", true);
            response.put("type", "FREESHIP");
            response.put("value", 150);
            response.put("message", "Free Shipping applied!");
        } else {
            response.put("valid", false);
            response.put("message", "Invalid promo code.");
        }
        return ResponseEntity.ok(response);
    }

    // ── ORDER SUCCESS PAGE ──
    @GetMapping("/success/{orderId}")
    public String orderSuccess(@PathVariable Long orderId, Model model, HttpSession session) {
        orderService.getOrderById(orderId).ifPresent(order -> {
            model.addAttribute("order", order);
            // Format short order ID like original project
            String shortId = String.format("%08d", order.getId()).toUpperCase();
            model.addAttribute("shortOrderId", "#" + shortId);
        });
        model.addAttribute("cartCount", cartService.getCartCount(session));
        return "order-success";
    }
}
