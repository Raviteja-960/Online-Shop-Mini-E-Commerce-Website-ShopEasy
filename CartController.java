package com.shopeasy.controller;

import com.shopeasy.model.CartItem;
import com.shopeasy.model.Product;
import com.shopeasy.service.CartService;
import com.shopeasy.service.ProductService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final ProductService productService;

    // ── VIEW CART ──
    @GetMapping
    public String viewCart(Model model, HttpSession session) {
        List<CartItem> cart = cartService.getCart(session);
        model.addAttribute("cartItems", cart);
        model.addAttribute("cartTotal", cartService.getCartTotal(session));
        model.addAttribute("cartCount", cartService.getCartCount(session));
        return "cart";
    }

    // ── ADD TO CART ──
    @PostMapping("/add/{productId}")
    public String addToCart(@PathVariable Long productId,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        productService.getProductById(productId).ifPresentOrElse(
            product -> {
                CartItem item = CartItem.builder()
                        .productId(product.getId())
                        .productName(product.getName())
                        .price(product.getPrice())
                        .imageUrl(product.getImageUrl())
                        .quantity(1)
                        .build();
                cartService.addToCart(session, item);
                redirectAttributes.addFlashAttribute("toast", "\"" + product.getName() + "\" added to cart!");
            },
            () -> redirectAttributes.addFlashAttribute("error", "Product not found.")
        );
        return "redirect:/";
    }

    // ── INCREASE QUANTITY ──
    @PostMapping("/increase/{productId}")
    public String increaseQty(@PathVariable Long productId, HttpSession session) {
        cartService.updateQuantity(session, productId, +1);
        return "redirect:/cart";
    }

    // ── DECREASE QUANTITY ──
    @PostMapping("/decrease/{productId}")
    public String decreaseQty(@PathVariable Long productId, HttpSession session) {
        cartService.updateQuantity(session, productId, -1);
        return "redirect:/cart";
    }

    // ── REMOVE ITEM ──
    @PostMapping("/remove/{productId}")
    public String removeItem(@PathVariable Long productId, HttpSession session) {
        cartService.removeItem(session, productId);
        return "redirect:/cart";
    }

    // ── CLEAR CART ──
    @PostMapping("/clear")
    public String clearCart(HttpSession session) {
        cartService.clearCart(session);
        return "redirect:/cart";
    }
}
