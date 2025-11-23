package com.example.cartservice.application;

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
public class ProductClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${product-service.url:http://product-service}")
    private String productServiceUrl;

    public Mono<JsonNode> getProductById(UUID productId) {
        return webClientBuilder.baseUrl(productServiceUrl).build()
                .get()
                .uri("/api/products/{id}", productId)
                .retrieve()
        .onStatus(HttpStatusCode::is4xxClientError, response ->
                        Mono.error(new ProductNotFoundException("Product not found: " + productId)))
                .bodyToMono(JsonNode.class);
    }

    public static class ProductNotFoundException extends RuntimeException {
        public ProductNotFoundException(String message) {
            super(message);
        }
    }
}
