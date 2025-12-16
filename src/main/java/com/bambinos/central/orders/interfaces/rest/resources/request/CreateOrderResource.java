package com.bambinos.central.orders.interfaces.rest.resources.request;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderResource(
        @NotNull(message = "CustomerId is required") Long customerId,
        @NotNull(message = "StoreId is required") Long storeId,
        List<AddOrderLineResource> orderLines,
        String couponCode
) {
}
