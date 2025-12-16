package com.bambinos.central.catalog.domain.services;

import com.bambinos.central.catalog.domain.model.aggregates.Product;
import com.bambinos.central.catalog.domain.model.entities.Category;
import com.bambinos.central.catalog.domain.model.entities.ProductVariant;

import java.math.BigDecimal;
import java.util.Map;

public interface CatalogCommandService {
    Product createProduct(String name, String description, Long categoryId);
    Product updateProduct(Long productId, String name, String description, Long categoryId);
    void discontinueProduct(Long productId);
    void publishProduct(Long productId);
    void unpublishProduct(Long productId);
    ProductVariant addVariant(Long productId, String sku, Map<String, String> attributes, BigDecimal price);
    void removeVariant(Long productId, Long variantId);
    void addImageToProduct(Long productId, String url, String type, int position);
    void addImageToVariant(Long productId, Long variantId, String url, String type, int position);


    void removeImageFromProduct(Long productId, Long imageId);
    void removeImageFromVariant(Long productId, Long variantId, Long imageId);
    void changePrimaryImage(Long productId, Long variantId, Long imageId);
    Category createCategory(String name, Long parentId);

}
