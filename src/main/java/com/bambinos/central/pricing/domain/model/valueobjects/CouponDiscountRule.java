package com.bambinos.central.pricing.domain.model.valueobjects;

import jakarta.persistence.Embeddable;
import lombok.Getter;

import java.math.BigDecimal;

/**
 * Value Object que representa una regla de descuento para cupones
 * Encapsula la lógica de cálculo del descuento
 */
@Getter
@Embeddable
public class CouponDiscountRule {
    private DiscountType type;
    private BigDecimal value;
    private BigDecimal maxDiscountAmount; // Para limitar descuentos porcentuales

    protected CouponDiscountRule() {}

    public CouponDiscountRule(DiscountType type, BigDecimal value, BigDecimal maxDiscountAmount) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Discount value must be greater than zero");
        }

        if (type == DiscountType.PERCENTAGE && value.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Percentage discount cannot exceed 100%");
        }

        this.type = type;
        this.value = value;
        this.maxDiscountAmount = maxDiscountAmount;
    }

    /**
     * Aplica el descuento sobre un monto base
     * @param baseAmount Monto base sobre el cual aplicar el descuento
     * @return Monto final después del descuento
     */
    public BigDecimal applyDiscount(BigDecimal baseAmount) {
        if (baseAmount == null || baseAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return baseAmount;
        }

        BigDecimal discountAmount;

        if (type == DiscountType.PERCENTAGE) {
            discountAmount = baseAmount.multiply(value).divide(BigDecimal.valueOf(100));

            // Aplicar límite máximo de descuento si existe
            if (maxDiscountAmount != null && discountAmount.compareTo(maxDiscountAmount) > 0) {
                discountAmount = maxDiscountAmount;
            }
        } else {
            discountAmount = value;
        }

        BigDecimal finalAmount = baseAmount.subtract(discountAmount);
        return finalAmount.max(BigDecimal.ZERO); // No puede ser negativo
    }

    /**
     * Calcula solo el monto del descuento sin aplicarlo
     */
    public BigDecimal calculateDiscountAmount(BigDecimal baseAmount) {
        if (baseAmount == null || baseAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal discountAmount;

        if (type == DiscountType.PERCENTAGE) {
            discountAmount = baseAmount.multiply(value).divide(BigDecimal.valueOf(100));

            if (maxDiscountAmount != null && discountAmount.compareTo(maxDiscountAmount) > 0) {
                discountAmount = maxDiscountAmount;
            }
        } else {
            discountAmount = value.min(baseAmount); // No puede descontar más que el total
        }

        return discountAmount;
    }
}

