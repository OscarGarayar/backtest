package com.bambinos.central.shared.domain.model.events;

public record VariantCreatedEvent(Long productId, Long variantId, String sku) {
}
