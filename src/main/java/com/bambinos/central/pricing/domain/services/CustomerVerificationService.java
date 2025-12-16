package com.bambinos.central.pricing.domain.services;

/**
 * Service de dominio para verificar información del cliente
 * Usado por el sistema de cupones para validar restricciones
 */
public interface CustomerVerificationService {

    /**
     * Verifica si un cliente está realizando su primera compra
     * @param customerId ID del cliente
     * @return true si es la primera compra del cliente
     */
    boolean isFirstPurchase(Long customerId);
}

