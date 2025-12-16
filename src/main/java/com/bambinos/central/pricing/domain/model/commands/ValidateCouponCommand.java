package com.bambinos.central.pricing.domain.model.commands;

import java.math.BigDecimal;

/**
 * Command para validar un cupón antes de aplicarlo
 * Verifica todas las restricciones sin registrar el uso
 */
public record ValidateCouponCommand(
        String couponCode,
        BigDecimal purchaseAmount,
        Long customerId
) {
}

