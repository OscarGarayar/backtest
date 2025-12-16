package com.bambinos.central.shared.domain.model.events;

public record ShipmentCreatedEvent(Long orderId, String trackingNumber) {
}
