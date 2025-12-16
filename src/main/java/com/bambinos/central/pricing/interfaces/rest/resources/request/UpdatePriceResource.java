package com.bambinos.central.pricing.interfaces.rest.resources.request;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpdatePriceResource(
        @NotNull BigDecimal newPrice
        ) {
}
