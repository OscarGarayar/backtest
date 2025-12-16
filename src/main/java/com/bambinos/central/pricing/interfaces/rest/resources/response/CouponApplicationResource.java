package com.bambinos.central.pricing.interfaces.rest.resources.response;

import java.math.BigDecimal;

/**
 * Resource de respuesta al aplicar/validar un cupón
 */
public record CouponApplicationResource(
        String couponCode,
        BigDecimal originalAmount,
        BigDecimal discountAmount,
        BigDecimal finalAmount,
        String discountType,
        boolean applied,
        String message
) {
}

