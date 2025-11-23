package com.example.orderservice.application;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class CartClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${cart-service.url:http://cart-service}")
    private String cartServiceUrl;

    public Mono<JsonNode> getCartById(UUID cartId) {
        return webClientBuilder.baseUrl(cartServiceUrl).build()
                .get()
                .uri("/api/carts/{id}", cartId)
                .retrieve()
        .onStatus(HttpStatusCode::is4xxClientError, response ->
                        Mono.error(new CartNotFoundException("Cart not found: " + cartId)))
                .bodyToMono(JsonNode.class);
    }

    public static class CartNotFoundException extends RuntimeException {
        public CartNotFoundException(String message) {
            super(message);
        }
    }
}
