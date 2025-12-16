package com.bambinos.central.catalog.interfaces.rest.resources.response;

import java.util.List;
import java.util.Map;

public record ProductVariantResource(
        Long id,
        String sku,
        Map<String, String> attributes,
        String status,
        List<ProductImageResource> images
        ) {
}
