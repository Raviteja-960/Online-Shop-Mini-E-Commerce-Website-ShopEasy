package com.shopeasy.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Customer Details ──
    @NotBlank(message = "Name is required")
    private String customerName;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Enter valid 10-digit phone number")
    private String customerPhone;

    private String customerEmail;

    @NotBlank(message = "Address is required")
    @Column(length = 500)
    private String address;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "^[0-9]{6}$", message = "Enter valid 6-digit pincode")
    private String pincode;

    // ── Order Details ──
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    private String shippingMethod;
    
    private Double shippingCost;
    
    private String promoCode;
    
    private Double discountAmount;
    
    @Column(length = 500)
    private String deliveryInstructions;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    @Column(nullable = false)
    private Double totalAmount;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<OrderItem> items;

    @Column(updatable = false)
    private LocalDateTime orderedAt;

    @PrePersist
    protected void onCreate() {
        orderedAt = LocalDateTime.now();
    }

    // ── Enums ──
    public enum PaymentMethod {
        COD, UPI, CARD
    }

    public enum OrderStatus {
        PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
    }
}
