package com.bambinos.central.orders.application.internal.outboundservices.acl;

/**
 * ACL (Anti-Corruption Layer) para comunicación con Store Bounded Context
 * Valida que las tiendas existan y estén activas antes de crear órdenes de pickup
 */
public interface ExternalStoreService {

    /**
     * Valida que una tienda exista y esté activa
     * @param storeId ID de la tienda a validar
     * @return true si la tienda existe y está activa, false en caso contrario
     */
    boolean isStoreActiveAndAvailable(Long storeId);

    /**
     * Obtiene el nombre de una tienda (para mensajes de error más descriptivos)
     * @param storeId ID de la tienda
     * @return nombre de la tienda o null si no existe
     */
    String getStoreName(Long storeId);
}

