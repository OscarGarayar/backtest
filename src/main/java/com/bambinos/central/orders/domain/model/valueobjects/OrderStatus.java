package com.bambinos.central.orders.domain.model.valueobjects;

public enum OrderStatus {
    CREATED,           // Orden creada, aún en carrito
    CONFIRMED,         // Orden confirmada, esperando pago
    PAID,              // Pago confirmado manualmente, preparando pedido
    READY_FOR_PICKUP,  // Pedido listo para recoger
    COMPLETED,         // Pedido completado (entregado)
    CANCELLED          // Orden cancelada
}
