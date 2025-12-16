package com.bambinos.central.pricing.domain.model.commands;

import java.math.BigDecimal;

/**
 * Command para aplicar un cupón sobre un monto de compra
 * Este command calcula el descuento sin modificar precios en DB
 */
public record ApplyCouponCommand(
        String couponCode,
        BigDecimal purchaseAmount,
        Long customerId // Para verificar si es primera compra
) {
}

