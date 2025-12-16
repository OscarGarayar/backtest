package com.bambinos.central.shared.domain.model.events;

public record PaymentFailedEvent(Long orderId, String reason) {
}
