package com.bambinos.central.shared.domain.model.events;

public record StockReservationFailedEvent(Long orderId, String reason) {
}
