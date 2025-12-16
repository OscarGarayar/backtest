package com.bambinos.central.pricing.interfaces.rest.resources.request;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreatePriceResource(
        @NotNull Long variantId,
        @NotNull BigDecimal basePrice
        ) {
}
