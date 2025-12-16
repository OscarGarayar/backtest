package com.bambinos.central.Inventory.interfaces.rest.resources.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateInventoryItemResource(
        @NotNull(message = "Product is required")
        Long productId,
        @NotNull(message = "variant is required")
        Long variantId,
        @NotBlank(message = "Sku is required")
        String sku
) {
}
