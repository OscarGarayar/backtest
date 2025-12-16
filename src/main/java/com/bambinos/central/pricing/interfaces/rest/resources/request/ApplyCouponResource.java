package com.bambinos.central.pricing.interfaces.rest.resources.request;

import java.math.BigDecimal;

/**
 * Resource para aplicar un cupón y registrar su uso
 */
public record ApplyCouponResource(
        String couponCode,
        BigDecimal purchaseAmount,
        Long customerId
) {
}

