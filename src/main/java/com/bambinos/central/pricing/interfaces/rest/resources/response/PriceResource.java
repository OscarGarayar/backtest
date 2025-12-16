package com.bambinos.central.pricing.interfaces.rest.resources.response;

import java.math.BigDecimal;

public record PriceResource(
        Long id,
        Long variantId,
        BigDecimal basePrice,
        BigDecimal finalPrice,
        boolean active
) {
}
