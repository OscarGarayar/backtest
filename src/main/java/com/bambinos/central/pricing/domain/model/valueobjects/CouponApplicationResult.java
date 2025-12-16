package com.bambinos.central.pricing.domain.model.valueobjects;

import java.math.BigDecimal;

/**
 * Value Object que representa el resultado de aplicar un cupón
 * Contiene toda la información del descuento aplicado
 */
public record CouponApplicationResult(
        String couponCode,
        BigDecimal originalAmount,
        BigDecimal discountAmount,
        BigDecimal finalAmount,
        String discountType,
        boolean applied,
        String message
) {
    /**
     * Crea un resultado exitoso
     */
    public static CouponApplicationResult success(String couponCode, BigDecimal originalAmount,
                                                   BigDecimal discountAmount, BigDecimal finalAmount,
                                                   String discountType) {
        return new CouponApplicationResult(
                couponCode,
                originalAmount,
                discountAmount,
                finalAmount,
                discountType,
                true,
                "Coupon applied successfully"
        );
    }

    /**
     * Crea un resultado fallido
     */
    public static CouponApplicationResult failure(String couponCode, BigDecimal originalAmount, String message) {
        return new CouponApplicationResult(
                couponCode,
                originalAmount,
                BigDecimal.ZERO,
                originalAmount,
                null,
                false,
                message
        );
    }
}

