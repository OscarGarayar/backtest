package com.bambinos.central.orders.domain.services;

import com.bambinos.central.orders.domain.model.aggregates.Order;

public interface WhatsAppNotificationService {
    void sendPaymentInstructions(Order order, String customerPhone);
    void notifyOrderReady(Order order, String customerPhone);
    void notifyOrderReadyWithPickupCode(Order order, String customerPhone, String pickupCode);
}
