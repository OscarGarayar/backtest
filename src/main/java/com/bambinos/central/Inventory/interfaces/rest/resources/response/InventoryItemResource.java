package com.bambinos.central.Inventory.interfaces.rest.resources.response;

public record InventoryItemResource(
        Long id,
        Long productId,
        Long variantId,
        String sku,
        int quantityOnHand,
        int reservedQuantity,
        int availableQuantity
) {
}
