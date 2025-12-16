package com.bambinos.central.pricing.domain.model.valueobjects;

import jakarta.persistence.Embeddable;
import lombok.Getter;

import java.math.BigDecimal;

/**
 * Value Object que representa las restricciones de uso de un cupón
 */
@Getter
@Embeddable
public class UsageRestrictions {
    private Integer maxUsages; // null = ilimitado
    private BigDecimal minPurchaseAmount; // Monto mínimo de compra
    private Boolean firstPurchaseOnly; // Solo para primera compra

    protected UsageRestrictions() {}

    public UsageRestrictions(Integer maxUsages, BigDecimal minPurchaseAmount, Boolean firstPurchaseOnly) {
        if (maxUsages != null && maxUsages <= 0) {
            throw new IllegalArgumentException("Max usages must be greater than zero if specified");
        }

        if (minPurchaseAmount != null && minPurchaseAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Minimum purchase amount cannot be negative");
        }

        this.maxUsages = maxUsages;
        this.minPurchaseAmount = minPurchaseAmount != null ? minPurchaseAmount : BigDecimal.ZERO;
        this.firstPurchaseOnly = firstPurchaseOnly != null ? firstPurchaseOnly : false;
    }

    /**
     * Verifica si el cupón tiene límite de usos
     */
    public boolean hasMaxUsages() {
        return maxUsages != null;
    }

    /**
     * Verifica si el monto de compra cumple con el mínimo requerido
     */
    public boolean meetsMinimumPurchase(BigDecimal purchaseAmount) {
        if (purchaseAmount == null) {
            return false;
        }
        return purchaseAmount.compareTo(minPurchaseAmount) >= 0;
    }

    /**
     * Verifica si es solo para primera compra
     */
    public boolean isFirstPurchaseOnly() {
        return firstPurchaseOnly;
    }
}

