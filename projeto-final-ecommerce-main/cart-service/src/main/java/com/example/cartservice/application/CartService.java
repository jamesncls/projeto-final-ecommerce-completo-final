package com.example.cartservice.application;

import com.example.cartservice.domain.Cart;
import com.example.cartservice.domain.CartItem;
import com.example.cartservice.infrastructure.persistence.CartRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductClient productClient;

    @Transactional
    public Cart createCart(UUID userId) {
        Cart cart = Cart.builder()
                .userId(userId)
                .build();
        return cartRepository.save(cart);
    }

    @Transactional(readOnly = true)
    public Cart getCartById(UUID cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found with id: " + cartId));
    }

    @Transactional
    public Cart addItemToCart(UUID cartId, CartItem item) {
        Cart cart = getCartById(cartId);

        // 1. Validate stock by calling product-service
        JsonNode productNode = productClient.getProductById(item.getProductId()).block(); // Blocking for simplicity in this example
        
        if (productNode == null) {
            throw new ProductClient.ProductNotFoundException("Product not found: " + item.getProductId());
        }

        int stockQuantity = productNode.get("stockQuantity").asInt();
        BigDecimal price = productNode.get("price").decimalValue();
        String productName = productNode.get("name").asText();

        if (stockQuantity < item.getQuantity()) {
            throw new InsufficientStockException("Insufficient stock for product: " + productName);
        }
        
        // Ensure the price is correct
        item.setPrice(price);
        item.setProductName(productName);

        // 2. Check if item already exists and update quantity
        cart.getItems().stream()
                .filter(i -> i.getProductId().equals(item.getProductId()) && 
                             i.getSelectedColor().equals(item.getSelectedColor()) &&
                             i.getSelectedSize().equals(item.getSelectedSize()))
                .findFirst()
                .ifPresentOrElse(
                        existingItem -> existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity()),
                        () -> cart.getItems().add(item)
                );

        return cartRepository.save(cart);
    }

    @Transactional
    public Cart removeItemFromCart(UUID cartId, UUID itemId) {
        Cart cart = getCartById(cartId);
        
        // Assuming itemId is the productId for simplicity in this quick implementation
        boolean removed = cart.getItems().removeIf(item -> item.getProductId().equals(itemId));

        if (!removed) {
            throw new CartItemNotFoundException("Item not found in cart with id: " + itemId);
        }

        return cartRepository.save(cart);
    }

    public static class CartNotFoundException extends RuntimeException {
        public CartNotFoundException(String message) {
            super(message);
        }
    }

    public static class InsufficientStockException extends RuntimeException {
        public InsufficientStockException(String message) {
            super(message);
        }
    }
    
    public static class CartItemNotFoundException extends RuntimeException {
        public CartItemNotFoundException(String message) {
            super(message);
        }
    }
}
