package com.bambinos.central.orders.domain.model.events;

import java.util.List;

public record OrderPaidEvent(
        Long orderId,
        List<OrderLineCreated> orderLines,
        Long customerId
) {
}
