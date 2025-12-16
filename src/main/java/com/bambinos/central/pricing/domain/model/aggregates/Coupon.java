package com.bambinos.central.pricing.domain.model.aggregates;

import com.bambinos.central.pricing.domain.model.valueobjects.*;
import com.bambinos.central.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Aggregate Root que representa un cupón de descuento
 * Los cupones se aplican sobre el precio final sin modificar los precios originales
 */
@Getter
@Entity
@Table(name = "coupons")
public class Coupon extends AuditableAbstractAggregateRoot<Coupon> {

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false)
    private String description;

    @Embedded
    private CouponDiscountRule discountRule;

    @Embedded
    private ValidityPeriod validityPeriod;

    @Embedded
    private UsageRestrictions restrictions;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponStatus status;

    @Column(nullable = false)
    private Integer currentUsages;

    protected Coupon() {}

    /**
     * Constructor para crear un nuevo cupón
     */
    public Coupon(String code, String description, CouponDiscountRule discountRule,
                  ValidityPeriod validityPeriod, UsageRestrictions restrictions) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Coupon code cannot be null or empty");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be null or empty");
        }

        if (discountRule == null || validityPeriod == null || restrictions == null) {
            throw new IllegalArgumentException("Discount rule, validity period and restrictions cannot be null");
        }

        this.code = code.toUpperCase().trim();
        this.description = description;
        this.discountRule = discountRule;
        this.validityPeriod = validityPeriod;
        this.restrictions = restrictions;
        this.status = CouponStatus.DRAFT;
        this.currentUsages = 0;
    }

    // ========== Métodos de Activación/Estado ==========

    public void activate() {
        if (status == CouponStatus.ACTIVE) {
            throw new IllegalStateException("Coupon is already active");
        }

        if (status == CouponStatus.EXHAUSTED) {
            throw new IllegalStateException("Cannot activate exhausted coupon");
        }

        this.status = CouponStatus.ACTIVE;
    }

    public void deactivate() {
        if (status == CouponStatus.INACTIVE) {
            throw new IllegalStateException("Coupon is already inactive");
        }

        this.status = CouponStatus.INACTIVE;
    }

    // ========== Métodos de Validación ==========

    /**
     * Valida si el cupón puede ser aplicado
     */
    public boolean canBeApplied(BigDecimal purchaseAmount, boolean isFirstPurchase, LocalDate date) {
        // Verificar estado
        if (status != CouponStatus.ACTIVE) {
            return false;
        }

        // Verificar fecha de validez
        if (!validityPeriod.isActiveOn(date)) {
            return false;
        }

        // Verificar límite de usos
        if (restrictions.hasMaxUsages() && currentUsages >= restrictions.getMaxUsages()) {
            return false;
        }

        // Verificar monto mínimo
        if (!restrictions.meetsMinimumPurchase(purchaseAmount)) {
            return false;
        }

        // Verificar si es solo para primera compra
        if (restrictions.isFirstPurchaseOnly() && !isFirstPurchase) {
            return false;
        }

        return true;
    }

    /**
     * Valida si el cupón puede ser aplicado (usa fecha actual)
     */
    public boolean canBeApplied(BigDecimal purchaseAmount, boolean isFirstPurchase) {
        return canBeApplied(purchaseAmount, isFirstPurchase, LocalDate.now());
    }

    // ========== Métodos de Aplicación de Descuento ==========

    /**
     * Aplica el cupón y retorna el monto final con descuento
     * NO modifica precios en la base de datos, solo calcula el descuento
     */
    public BigDecimal applyDiscount(BigDecimal baseAmount) {
        return discountRule.applyDiscount(baseAmount);
    }

    /**
     * Calcula solo el monto del descuento sin aplicarlo
     */
    public BigDecimal calculateDiscountAmount(BigDecimal baseAmount) {
        return discountRule.calculateDiscountAmount(baseAmount);
    }

    // ========== Métodos de Uso ==========

    /**
     * Registra un uso del cupón
     * Incrementa el contador y actualiza el estado si alcanza el límite
     */
    public void use() {
        if (status != CouponStatus.ACTIVE) {
            throw new IllegalStateException("Cannot use an inactive coupon");
        }

        if (restrictions.hasMaxUsages() && currentUsages >= restrictions.getMaxUsages()) {
            throw new IllegalStateException("Coupon has reached maximum usages");
        }

        this.currentUsages++;

        // Actualizar estado si alcanzó el límite
        if (restrictions.hasMaxUsages() && currentUsages >= restrictions.getMaxUsages()) {
            this.status = CouponStatus.EXHAUSTED;
        }
    }

    // ========== Métodos de Consulta ==========

    public boolean isActive() {
        return status == CouponStatus.ACTIVE;
    }

    public boolean isExpired() {
        return !validityPeriod.isActiveToday();
    }

    public boolean isExhausted() {
        return restrictions.hasMaxUsages() && currentUsages >= restrictions.getMaxUsages();
    }

    public int getRemainingUsages() {
        if (!restrictions.hasMaxUsages()) {
            return Integer.MAX_VALUE; // Ilimitado
        }
        return Math.max(0, restrictions.getMaxUsages() - currentUsages);
    }
}

