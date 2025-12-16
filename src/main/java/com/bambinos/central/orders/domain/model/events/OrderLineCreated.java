package com.bambinos.central.orders.domain.model.events;

public record OrderLineCreated(
        Long variantId,
        int quantity
) {
}
