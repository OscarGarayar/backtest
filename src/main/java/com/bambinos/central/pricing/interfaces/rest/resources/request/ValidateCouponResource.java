package com.bambinos.central.pricing.interfaces.rest.resources.request;

import java.math.BigDecimal;

/**
 * Resource para validar un cupón antes de aplicarlo
 */
public record ValidateCouponResource(
        String couponCode,
        BigDecimal purchaseAmount,
        Long customerId
) {
}

