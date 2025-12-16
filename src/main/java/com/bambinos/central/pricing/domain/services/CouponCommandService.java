package com.bambinos.central.pricing.domain.services;

import com.bambinos.central.pricing.domain.model.aggregates.Coupon;
import com.bambinos.central.pricing.domain.model.commands.*;
import com.bambinos.central.pricing.domain.model.valueobjects.CouponApplicationResult;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Service de dominio para comandos relacionados con cupones
 * Incluye creación, activación y aplicación de cupones
 */
public interface CouponCommandService {

    /**
     * Crea un nuevo cupón
     */
    Coupon handle(CreateCouponCommand command);

    /**
     * Activa un cupón existente
     */
    Optional<Coupon> handle(ActivateCouponCommand command);

    /**
     * Desactiva un cupón existente
     */
    Optional<Coupon> handle(DeactivateCouponCommand command);

    /**
     * Valida si un cupón puede ser aplicado sin registrar el uso
     * @return CouponApplicationResult con información de validación
     */
    CouponApplicationResult handle(ValidateCouponCommand command);

    /**
     * Aplica un cupón sobre un monto de compra
     * Registra el uso del cupón y retorna el resultado completo
     * @return CouponApplicationResult con monto final y descuento aplicado
     */
    CouponApplicationResult handle(ApplyCouponCommand command);
}
