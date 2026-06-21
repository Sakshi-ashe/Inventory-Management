package com.inventory.management.controller;

import com.inventory.management.dto.request.CategoryRequestDto;
import com.inventory.management.dto.request.ProductRequestDto;
import com.inventory.management.dto.request.StockAdjustmentDto;
import com.inventory.management.entity.Category;
import com.inventory.management.entity.Product;
import com.inventory.management.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * Endpoint to create a new category.
     * POST http://localhost:8080/api/inventory/categories
     */
    @PostMapping("/categories")
    public ResponseEntity<Category> createCategory(@Valid @RequestBody CategoryRequestDto request) {
        Category createdCategory = inventoryService.createCategory(request);
        return new ResponseEntity<>(createdCategory, HttpStatus.CREATED);
    }

    /**
     * Endpoint to create a brand new product in the catalog.
     * POST http://localhost:8080/api/inventory/products
     */
    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody ProductRequestDto request) {
        Product createdProduct = inventoryService.createProduct(request);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    /**
     * Endpoint to increment the stock of an existing product (Restock).
     * PATCH http://localhost:8080/api/inventory/products/{id}/restock
     */
    @PatchMapping("/products/{id}/restock")
    public ResponseEntity<Product> restock(
            @PathVariable Long id,
            @Valid @RequestBody StockAdjustmentDto adjustmentDto) {

        Product updatedProduct = inventoryService.restock(
                id,
                adjustmentDto.getQuantity(),
                adjustmentDto.getRemarks()
        );
        return ResponseEntity.ok(updatedProduct);
    }

    /**
     * Endpoint to decrement the stock of an existing product (Dispatch/Sale).
     * PATCH http://localhost:8080/api/inventory/products/{id}/dispatch
     */
    @PatchMapping("/products/{id}/dispatch")
    public ResponseEntity<Product> dispatch(
            @PathVariable Long id,
            @Valid @RequestBody StockAdjustmentDto adjustmentDto) {

        Product updatedProduct = inventoryService.dispatch(
                id,
                adjustmentDto.getQuantity(),
                adjustmentDto.getRemarks()
        );
        return ResponseEntity.ok(updatedProduct);
    }
}