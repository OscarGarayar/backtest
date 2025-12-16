package com.bambinos.central.orders.interfaces.rest.resources.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddOrderLineResource(
        @NotNull(message = "Variant is required")
        Long variantId,
        @NotBlank(message = "SKU is required")
        String sku,
        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        Integer quantity
) {
}
