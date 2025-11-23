package com.example.cartservice.interfaces.rest;

import com.example.cartservice.application.CartService;
import com.example.cartservice.application.ProductClient;
import com.example.cartservice.domain.Cart;
import com.example.cartservice.domain.CartItem;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping
    public ResponseEntity<Cart> createCart(@RequestParam UUID userId) {
        Cart createdCart = cartService.createCart(userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCart);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cart> getCartById(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(cartService.getCartById(id));
        } catch (CartService.CartNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/items")
    public ResponseEntity<Cart> addItemToCart(@PathVariable UUID id, @Valid @RequestBody CartItem item) {
        try {
            Cart updatedCart = cartService.addItemToCart(id, item);
            return ResponseEntity.ok(updatedCart);
        } catch (CartService.CartNotFoundException | ProductClient.ProductNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (CartService.InsufficientStockException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build(); // Should return a more descriptive error
        }
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<Cart> removeItemFromCart(@PathVariable UUID id, @PathVariable UUID itemId) {
        try {
            Cart updatedCart = cartService.removeItemFromCart(id, itemId);
            return ResponseEntity.ok(updatedCart);
        } catch (CartService.CartNotFoundException | CartService.CartItemNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
