package com.bambinos.central.shared.domain.model.events;

public record PrimaryImageChangedEvent(
        Long productId,
        boolean isVariantLevel
) {
}
