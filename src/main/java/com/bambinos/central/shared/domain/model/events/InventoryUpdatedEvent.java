package com.bambinos.central.shared.domain.model.events;

public record InventoryUpdatedEvent(Long productId, Long variantId, int availableQty) {
}
