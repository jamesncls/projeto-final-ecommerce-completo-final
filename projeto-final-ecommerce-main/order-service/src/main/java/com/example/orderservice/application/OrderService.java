package com.example.orderservice.application;

import com.example.orderservice.domain.Order;
import com.example.orderservice.domain.OrderFactory;
import com.example.orderservice.infrastructure.persistence.OrderRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartClient cartClient;

    @Transactional
    public Order createOrderFromCart(UUID cartId) {
        // 1. Fetch cart data from cart-service
        JsonNode cartNode = cartClient.getCartById(cartId).block(); // Blocking for simplicity

        if (cartNode == null) {
            throw new CartClient.CartNotFoundException("Cart not found with id: " + cartId);
        }

        // 2. Use Factory to create Order
        Order order = OrderFactory.createOrderFromCart(cartNode);

        // 3. Save the order
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOrderById(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByUserId(UUID userId) {
        return orderRepository.findByUserId(userId);
    }

    public static class OrderNotFoundException extends RuntimeException {
        public OrderNotFoundException(String message) {
            super(message);
        }
    }
}
