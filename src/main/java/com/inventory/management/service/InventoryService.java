package com.inventory.management.service;

import com.inventory.management.dto.request.CategoryRequestDto;
import com.inventory.management.dto.request.ProductRequestDto;
import com.inventory.management.entity.Category;
import com.inventory.management.entity.Product;

public interface InventoryService {
    Product createProduct(ProductRequestDto request);
    Product restock(Long productId, Integer quantity, String remarks);
    Product dispatch(Long productId, Integer quantity, String remarks);
    Category createCategory(CategoryRequestDto request);
}