package com.bambinos.central.pricing.domain.services;

import com.bambinos.central.pricing.domain.model.aggregates.Coupon;

import java.util.List;
import java.util.Optional;

/**
 * Service de dominio para queries relacionadas con cupones
 */
public interface CouponQueryService {

    /**
     * Busca un cupón por su código
     */
    Optional<Coupon> findByCode(String code);

    /**
     * Busca un cupón por su ID
     */
    Optional<Coupon> findById(Long id);

    /**
     * Lista todos los cupones activos
     */
    List<Coupon> findAllActive();

    /**
     * Lista todos los cupones
     */
    List<Coupon> findAll();
}

