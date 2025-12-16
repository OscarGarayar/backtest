package com.bambinos.central.orders.domain.model.events;

import java.util.List;

public record OrderCreatedEvent(
        Long orderId,
        Long customerId,
        List<OrderLineCreated> orderLines
) {}