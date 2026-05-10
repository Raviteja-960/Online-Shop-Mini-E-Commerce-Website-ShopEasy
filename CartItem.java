package com.shopeasy.model;

import lombok.*;
import java.io.Serializable;

/**
 * CartItem — stored in HTTP session (replaces localStorage from original project)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem implements Serializable {

    private Long productId;
    private String productName;
    private Double price;
    private String imageUrl;
    private Integer quantity;

    public Double getItemTotal() {
        return price * quantity;
    }
}
