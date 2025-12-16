package com.bambinos.central.orders.interfaces.rest.transform;

import com.bambinos.central.orders.domain.model.entities.OrderLine;
import com.bambinos.central.orders.interfaces.rest.resources.response.OrderLineResource;

public class OrderLineResourceFromEntityAssembler {
    public static OrderLineResource toResource(OrderLine line) {
        return new OrderLineResource(
                line.getId(),
                line.getVariantId(),
                line.getSku(),
                line.getQuantity().getValue(),
                line.getUnitPrice().getAmount(),
                line.getLineTotal().getAmount()
        );
    }
}
