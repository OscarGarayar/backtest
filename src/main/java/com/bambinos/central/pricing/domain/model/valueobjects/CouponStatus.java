package com.bambinos.central.pricing.domain.model.valueobjects;

/**
 * Estado del cupón en su ciclo de vida
 */
public enum CouponStatus {
    DRAFT,        // Creado pero no activado
    ACTIVE,       // Activo y disponible para uso
    INACTIVE,     // Desactivado manualmente
    EXPIRED,      // Expirado por fecha
    EXHAUSTED     // Alcanzó el límite de usos
}

