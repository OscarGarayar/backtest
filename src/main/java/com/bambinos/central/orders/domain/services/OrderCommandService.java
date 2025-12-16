package com.bambinos.central.orders.domain.services;

import com.bambinos.central.orders.domain.model.aggregates.Order;
import com.bambinos.central.orders.interfaces.rest.resources.request.AddOrderLineResource;

import java.util.List;

public interface OrderCommandService {
    Order createOrder(Long customerId, Long storeId, List<AddOrderLineResource> initialLines);
    Order createOrderWithCoupon(Long customerId, Long storeId, List<AddOrderLineResource> initialLines, String couponCode);
    void addOrderLine(Long orderId, AddOrderLineResource resource);
    void applyCoupon(Long orderId, String couponCode);
    void removeCoupon(Long orderId);
    void confirmOrder(Long orderId);
    void cancelOrder(Long orderId);
    void markOrderPaid(Long orderId);
    void markOrderReadyForPickup(Long orderId);
    void markOrderCompleted(Long orderId, String pickupCode);
}
