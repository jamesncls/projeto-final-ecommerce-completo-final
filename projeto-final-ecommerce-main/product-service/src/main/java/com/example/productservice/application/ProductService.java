package com.example.productservice.application;

import com.example.productservice.domain.Product;
import com.example.productservice.infrastructure.persistence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product findById(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
    }

    @Transactional
    public Product create(Product product) {
        // Validation logic can be added here
        return productRepository.save(product);
    }

    @Transactional
    public Product update(UUID id, Product productDetails) {
        Product product = findById(id);
        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setCategory(productDetails.getCategory());
        product.setSizes(productDetails.getSizes());
        product.setColors(productDetails.getColors());
        product.setStockQuantity(productDetails.getStockQuantity());
        return productRepository.save(product);
    }

    @Transactional
    public void delete(UUID id) {
        productRepository.deleteById(id);
    }

    public static class ProductNotFoundException extends RuntimeException {
        public ProductNotFoundException(String message) {
            super(message);
        }
    }
}
