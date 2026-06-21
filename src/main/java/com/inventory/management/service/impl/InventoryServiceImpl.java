package com.inventory.management.service.impl;

import com.inventory.management.dto.request.CategoryRequestDto;
import com.inventory.management.dto.request.ProductRequestDto;
import com.inventory.management.entity.*;
import com.inventory.management.repository.*;
import com.inventory.management.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StockMovementRepository stockMovementRepository;

    @Override
    @Transactional
    public Category createCategory(CategoryRequestDto request) {
        // Basic business rule: No duplicate category names
        categoryRepository.findByName(request.getName()).ifPresent(c -> {
            throw new RuntimeException("Category with name '" + request.getName() + "' already exists");
        });

        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public Product createProduct(ProductRequestDto request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        if (productRepository.findBySku(request.getSku()).isPresent()) {
            throw new RuntimeException("Product with SKU " + request.getSku() + " already exists");
        }

        Product product = Product.builder()
                .sku(request.getSku())
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .category(category)
                .build();

        Product savedProduct = productRepository.save(product);

        // If initial stock is provided, log it as an incoming movement
        if (request.getQuantity() > 0) {
            StockMovement movement = StockMovement.builder()
                    .product(savedProduct)
                    .quantity(request.getQuantity())
                    .type(MovementType.INCOMING)
                    .remarks("Initial inventory setup")
                    .build();
            stockMovementRepository.save(movement);
        }

        return savedProduct;
    }

    @Override
    @Transactional
    public Product restock(Long productId, Integer quantity, String remarks) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setQuantity(product.getQuantity() + quantity);
        Product updatedProduct = productRepository.save(product);

        StockMovement movement = StockMovement.builder()
                .product(updatedProduct)
                .quantity(quantity)
                .type(MovementType.INCOMING)
                .remarks(remarks == null ? "Restock" : remarks)
                .build();
        stockMovementRepository.save(movement);

        return updatedProduct;
    }

    @Override
    @Transactional
    public Product dispatch(Long productId, Integer quantity, String remarks) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock! Available: " + product.getQuantity());
        }

        product.setQuantity(product.getQuantity() - quantity);
        Product updatedProduct = productRepository.save(product);

        StockMovement movement = StockMovement.builder()
                .product(updatedProduct)
                .quantity(quantity)
                .type(MovementType.OUTGOING)
                .remarks(remarks == null ? "Dispatch" : remarks)
                .build();
        stockMovementRepository.save(movement);

        return updatedProduct;
    }
}