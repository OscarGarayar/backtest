package com.bambinos.central.Inventory.interfaces.rest.transform;

import com.bambinos.central.Inventory.domain.model.entities.InventoryTransaction;
import com.bambinos.central.Inventory.interfaces.rest.resources.response.InventoryTransactionResource;

public class InventoryTransactionResourceFromEntityAssembler {
    public static InventoryTransactionResource toResource(InventoryTransaction tx){
        return new InventoryTransactionResource(
                tx.getId(),
                tx.getType().name(),
                tx.getQuantity().getValue(),
                tx.getTimestamp()
        );
    }
}
