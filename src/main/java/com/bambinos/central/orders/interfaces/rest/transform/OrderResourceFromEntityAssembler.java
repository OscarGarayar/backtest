package com.bambinos.central.orders.interfaces.rest.transform;

import com.bambinos.central.orders.domain.model.aggregates.Order;
import com.bambinos.central.orders.interfaces.rest.resources.response.OrderResource;

import java.util.stream.Collectors;

public class OrderResourceFromEntityAssembler{
    public static OrderResource toResource(Order order) {
        return new OrderResource(
                order.getId(),
                order.getCustomerId(),
                order.getStoreId(),
                order.getOrderNumber().getValue(),
                order.getStatus().name(),
                order.getPickupCode(),
                order.getSubtotalAmount().getAmount(),
                order.getDiscountInfo().getCouponCode(),
                order.getDiscountInfo().getDiscountAmount(),
                order.getTotalAmount().getAmount(),
                order.getOrderLines()
                        .stream()
                        .map(OrderLineResourceFromEntityAssembler::toResource)
                        .collect(Collectors.toList())
        );
    }
}
