package com.bambinos.central.orders.domain.model.events;

import java.util.List;

public record OrderCancelledEvent
        (Long orderId,
         String reason,
         List<OrderLineCreated> orderLines) {
}
