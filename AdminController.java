package com.shopeasy.controller;

import com.shopeasy.model.Order;
import com.shopeasy.model.Product;
import com.shopeasy.service.CartService;
import com.shopeasy.service.OrderService;
import com.shopeasy.service.ProductService;
import com.shopeasy.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProductService productService;
    private final OrderService orderService;
    private final UserService userService;
    private final CartService cartService;

    // ── ADMIN DASHBOARD ──
    @GetMapping
    public String dashboard(Model model, HttpSession session) {
        model.addAttribute("productCount", productService.getProductCount());
        model.addAttribute("orderCount", orderService.getOrderCount());
        model.addAttribute("userCount", userService.getUserCount());
        model.addAttribute("totalRevenue", orderService.getTotalRevenue());
        model.addAttribute("recentOrders", orderService.getAllOrders());
        model.addAttribute("cartCount", cartService.getCartCount(session));
        return "admin/dashboard";
    }

    // ── PRODUCTS PAGE ──
    @GetMapping("/products")
    public String adminProducts(Model model, HttpSession session) {
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("newProduct", new Product());
        model.addAttribute("cartCount", cartService.getCartCount(session));
        return "admin/products";
    }

    // ── ADD PRODUCT ──
    @PostMapping("/products/add")
    public String addProduct(@Valid @ModelAttribute("newProduct") Product product,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes,
                             Model model,
                             HttpSession session) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("products", productService.getAllProducts());
            model.addAttribute("cartCount", cartService.getCartCount(session));
            return "admin/products";
        }

        productService.saveProduct(product);
        redirectAttributes.addFlashAttribute("success", "Product \"" + product.getName() + "\" added successfully!");
        return "redirect:/admin/products";
    }

    // ── DELETE PRODUCT ──
    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.getProductById(id).ifPresent(p -> {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("success", "Product deleted.");
        });
        return "redirect:/admin/products";
    }

    // ── ORDERS PAGE ──
    @GetMapping("/orders")
    public String adminOrders(Model model, HttpSession session) {
        model.addAttribute("orders", orderService.getAllOrders());
        model.addAttribute("orderStatuses", Order.OrderStatus.values());
        model.addAttribute("cartCount", cartService.getCartCount(session));
        return "admin/orders";
    }

    // ── UPDATE ORDER STATUS ──
    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam String status,
                                    RedirectAttributes redirectAttributes) {
        try {
            Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
            orderService.updateStatus(id, orderStatus);
            redirectAttributes.addFlashAttribute("success", "Order #" + id + " status updated to " + status);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update status: " + e.getMessage());
        }
        return "redirect:/admin/orders";
    }
}
