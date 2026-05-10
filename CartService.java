package com.shopeasy.service;

import com.shopeasy.model.CartItem;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private static final String CART_SESSION_KEY = "shopeasy_cart";

    // ── GET CART ──
    @SuppressWarnings("unchecked")
    public List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    // ── ADD TO CART ──
    public void addToCart(HttpSession session, CartItem newItem) {
        List<CartItem> cart = getCart(session);

        Optional<CartItem> existing = cart.stream()
                .filter(item -> item.getProductId().equals(newItem.getProductId()))
                .findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + 1);
        } else {
            newItem.setQuantity(1);
            cart.add(newItem);
        }
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    // ── UPDATE QUANTITY ──
    public void updateQuantity(HttpSession session, Long productId, int delta) {
        List<CartItem> cart = getCart(session);
        cart.stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .ifPresent(item -> {
                    int newQty = item.getQuantity() + delta;
                    if (newQty <= 0) {
                        cart.remove(item);
                    } else {
                        item.setQuantity(newQty);
                    }
                });
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    // ── REMOVE ITEM ──
    public void removeItem(HttpSession session, Long productId) {
        List<CartItem> cart = getCart(session);
        cart.removeIf(item -> item.getProductId().equals(productId));
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    // ── CLEAR CART ──
    public void clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    // ── CART COUNT (total items) ──
    public int getCartCount(HttpSession session) {
        return getCart(session).stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    // ── CART TOTAL PRICE ──
    public double getCartTotal(HttpSession session) {
        return getCart(session).stream()
                .mapToDouble(CartItem::getItemTotal)
                .sum();
    }
}
