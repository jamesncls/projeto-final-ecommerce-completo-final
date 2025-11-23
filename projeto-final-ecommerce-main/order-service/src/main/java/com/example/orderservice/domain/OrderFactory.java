package com.example.orderservice.domain;

import com.fasterxml.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderFactory {

    public static Order createOrderFromCart(JsonNode cartNode) {
        UUID userId = UUID.fromString(cartNode.get("userId").asText());
        BigDecimal total = cartNode.get("total").decimalValue();
        JsonNode itemsNode = cartNode.get("items");
        List<OrderItem> items = new ArrayList<>();

        if (itemsNode.isArray()) {
            for (JsonNode itemNode : itemsNode) {
                OrderItem item = OrderItem.builder()
                        .productId(UUID.fromString(itemNode.get("productId").asText()))
                        .productName(itemNode.get("productName").asText())
                        .selectedSize(itemNode.get("selectedSize").asText())
                        .selectedColor(itemNode.get("selectedColor").asText())
                        .quantity(itemNode.get("quantity").asInt())
                        .price(itemNode.get("price").decimalValue())
                        .build();
                items.add(item);
            }
        }

        return Order.builder()
                .userId(userId)
                .items(items)
                .total(total)
                .status(OrderStatus.NEW)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
