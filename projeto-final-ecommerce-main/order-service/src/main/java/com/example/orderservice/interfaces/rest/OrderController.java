package com.example.orderservice.interfaces.rest;

import com.example.orderservice.application.CartClient;
import com.example.orderservice.application.OrderService;
import com.example.orderservice.domain.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestParam UUID cartId) {
        try {
            Order createdOrder = orderService.createOrderFromCart(cartId);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
        } catch (CartClient.CartNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build(); // Cart not found
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(orderService.getOrderById(id));
        } catch (OrderService.OrderNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId));
    }
}
