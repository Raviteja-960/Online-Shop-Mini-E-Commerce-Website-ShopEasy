package com.shopeasy.service;

import com.shopeasy.model.Product;
import com.shopeasy.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    // ── GET ALL PRODUCTS ──
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // ── GET BY ID ──
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // ── FILTER BY CATEGORY ──
    public List<Product> getProductsByCategory(String category) {
        if (category == null || category.equalsIgnoreCase("all")) {
            return productRepository.findAll();
        }
        return productRepository.findByCategory(category.toLowerCase());
    }

    // ── SEARCH PRODUCTS ──
    public List<Product> searchProducts(String query) {
        if (query == null || query.isBlank()) {
            return productRepository.findAll();
        }
        return productRepository.searchProducts(query.trim());
    }

    // ── FILTER + SEARCH COMBINED ──
    public List<Product> filterAndSearch(String category, String query) {
        String cat = (category == null || category.isBlank()) ? "all" : category;
        String q   = (query == null) ? "" : query.trim();
        return productRepository.findByCategoryAndSearch(cat, q);
    }

    // ── SORT BY PRICE ──
    public List<Product> getSortedByPrice(String direction) {
        if ("high".equalsIgnoreCase(direction)) {
            return productRepository.findAllByOrderByPriceDesc();
        }
        return productRepository.findAllByOrderByPriceAsc();
    }

    // ── GET ALL CATEGORIES ──
    public List<String> getAllCategories() {
        return productRepository.findAllCategories();
    }

    // ── SAVE PRODUCT (Admin) ──
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    // ── DELETE PRODUCT (Admin) ──
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // ── COUNT ──
    public long getProductCount() {
        return productRepository.count();
    }
}
