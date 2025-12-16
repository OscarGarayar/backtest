package com.bambinos.central.catalog.interfaces.rest.resources.request;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.util.Map;

public record AddVariantResource(
        @NotBlank(message = "SKU is required")
        String sku,
        Map<String, String> attributes,
        BigDecimal price
) {
}
