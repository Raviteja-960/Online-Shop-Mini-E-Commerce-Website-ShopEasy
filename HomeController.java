package com.shopeasy.controller;

import com.shopeasy.model.Product;
import com.shopeasy.service.CartService;
import com.shopeasy.service.ProductService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;
    private final CartService cartService;

    // ── HOME PAGE ──
    @GetMapping("/")
    public String home(
            @RequestParam(required = false, defaultValue = "all") String category,
            @RequestParam(required = false, defaultValue = "") String search,
            @RequestParam(required = false, defaultValue = "default") String sort,
            Model model,
            HttpSession session) {

        List<Product> products;

        if (!search.isBlank()) {
            products = productService.filterAndSearch(category, search);
        } else if (!"all".equalsIgnoreCase(category)) {
            products = productService.getProductsByCategory(category);
        } else if ("low".equals(sort)) {
            products = productService.getSortedByPrice("low");
        } else if ("high".equals(sort)) {
            products = productService.getSortedByPrice("high");
        } else {
            products = productService.getAllProducts();
        }

        model.addAttribute("products", products);
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("searchQuery", search);
        model.addAttribute("sortOrder", sort);
        model.addAttribute("cartCount", cartService.getCartCount(session));

        return "index";
    }

    // ── PRODUCT DETAIL (optional extra page) ──
    @GetMapping("/products/{id}")
    public String productDetail(@PathVariable Long id, Model model, HttpSession session) {
        productService.getProductById(id).ifPresent(p -> model.addAttribute("product", p));
        model.addAttribute("cartCount", cartService.getCartCount(session));
        return "product-detail";
    }
}
