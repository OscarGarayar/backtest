package com.bambinos.central.catalog.domain.services;

import com.bambinos.central.catalog.domain.model.aggregates.Product;
import com.bambinos.central.catalog.domain.model.entities.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CatalogQueryService {
    Optional<Product> getProductById(Long productId);
    Optional<Product> getProductBySku(String sku);
    Page<Product> getAllProducts(int page, int size, String sortBy);
    List<Category> getAllCategories();
    List<Category> getSubcategories(Long parentId);
}
