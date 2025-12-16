package com.bambinos.central.shared.domain.model.events;

import java.math.BigDecimal;

public record PriceUpdatedEvent(Long variantId, BigDecimal newPrice) {
}
