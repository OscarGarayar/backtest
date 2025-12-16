package com.bambinos.central.Inventory.application.internal.eventhandler;

import com.bambinos.central.Inventory.domain.model.aggregates.InventoryItem;
import com.bambinos.central.Inventory.domain.model.valueobjects.SkuCode;
import com.bambinos.central.Inventory.infrastructure.persistence.jpa.InventoryItemRepository;
import com.bambinos.central.shared.domain.model.events.VariantAvailableForSaleEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventHandler {
    private final InventoryItemRepository inventoryItemRepository;

    public InventoryEventHandler(InventoryItemRepository inventoryItemRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
    }

    @EventListener
    public void handleVariantCreated(VariantAvailableForSaleEvent event){
        if (event.variantId() == null) {
            throw new IllegalStateException("Received VariantCreatedEvent with null variantId");
        }

        if(inventoryItemRepository.findByVariantId(event.variantId()).isEmpty()){
            InventoryItem item = new InventoryItem(
                    event.productId(),
                    event.variantId(),
                    new SkuCode(event.sku())
            );
            inventoryItemRepository.save(item);
        }
    }


}
