package com.example.orderservice.domain;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Embeddable
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @NotNull
    private UUID productId;

    @NotNull
    private String productName;

    @NotNull
    private String selectedSize;

    @NotNull
    private String selectedColor;

    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity;

    @NotNull
    private BigDecimal price;

    public BigDecimal getSubtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
