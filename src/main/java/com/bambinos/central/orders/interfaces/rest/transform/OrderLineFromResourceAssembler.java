package com.bambinos.central.orders.interfaces.rest.transform;

import com.bambinos.central.Inventory.domain.model.valueobjects.Quantity;
import com.bambinos.central.orders.interfaces.rest.resources.request.AddOrderLineResource;

public class OrderLineFromResourceAssembler {
    public static Quantity toQuantity(AddOrderLineResource resource) {
        return new Quantity(resource.quantity());
    }
}
