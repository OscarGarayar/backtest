package com.bambinos.central.Inventory.interfaces.rest.transform;

import com.bambinos.central.Inventory.domain.model.aggregates.InventoryItem;
import com.bambinos.central.Inventory.interfaces.rest.resources.response.InventoryItemResource;

public class InventoryItemResourceFromEntityAssembler {
    public static InventoryItemResource toResource(InventoryItem item){
        return new InventoryItemResource(
                item.getId(),
                item.getProductId(),
                item.getVariantId(),
                item.getSkuCode().skuCode(),
                item.getQuantityOnHand().getValue(),
                item.getReservedQuantity().getValue(),
                item.getAvailableQuantity()
        );
    }
}
