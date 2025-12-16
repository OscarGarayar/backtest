package com.bambinos.central.catalog.interfaces.rest.resources.response;

import java.util.List;

public record ProductResource(
        Long id,
        String name,
        String description,
        String status,
        String category,
        List<ProductVariantResource> variants,
        List<ProductImageResource> images
) {
}
