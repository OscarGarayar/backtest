package com.bambinos.central.orders.interfaces.rest.resources.response;

import java.math.BigDecimal;
import java.util.List;

public record OrderResource(
        Long id,
        Long customerId,
        Long storeId,
        String orderNumber,
        String status,
        String pickupCode,
        BigDecimal subtotalAmount,
        String couponCode,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        List<OrderLineResource> orderLines
) {
}
