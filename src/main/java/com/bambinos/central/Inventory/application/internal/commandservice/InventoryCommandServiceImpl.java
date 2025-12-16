package com.bambinos.central.Inventory.application.internal.commandservice;

import com.bambinos.central.Inventory.domain.model.aggregates.InventoryItem;
import com.bambinos.central.Inventory.domain.model.valueobjects.SkuCode;
import com.bambinos.central.Inventory.domain.service.InventoryCommandService;
import com.bambinos.central.Inventory.infrastructure.persistence.jpa.InventoryItemRepository;
import com.bambinos.central.shared.domain.model.events.InventoryUpdatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InventoryCommandServiceImpl implements InventoryCommandService {
    private final InventoryItemRepository inventoryItemRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    public InventoryCommandServiceImpl(InventoryItemRepository inventoryItemRepository, ApplicationEventPublisher applicationEventPublisher) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public InventoryItem createInventoryItem(Long productId, Long variantId, String sku) {
        InventoryItem item = new InventoryItem(productId, variantId, new SkuCode(sku));
        return inventoryItemRepository.save(item);
    }

    @Override
    public void increaseStock(Long variantId, int qty) {
        InventoryItem item = inventoryItemRepository.findByVariantId(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found"));
        item.increaseStock(qty);
        inventoryItemRepository.save(item);
        applicationEventPublisher.publishEvent(
                new InventoryUpdatedEvent(item.getProductId(), variantId, item.getAvailableQuantity())
        );
    }

    @Override
    public void decreaseStock(Long variantId, int qty) {
        InventoryItem item = inventoryItemRepository.findByVariantId(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found"));
        item.decreaseStock(qty);
        inventoryItemRepository.save(item);
        applicationEventPublisher.publishEvent(
                new InventoryUpdatedEvent(item.getProductId(), variantId, item.getAvailableQuantity())
        );
    }

    @Override
    public void reserveStock(Long variantId, int qty) {
        InventoryItem item = inventoryItemRepository.findByVariantId(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found"));
        item.reserveStock(qty);
        inventoryItemRepository.save(item);
    }

    @Override
    public void releaseStock(Long variantId, int qty) {
        InventoryItem item = inventoryItemRepository.findByVariantId(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found"));
        item.releaseStock(qty);
        inventoryItemRepository.save(item);
    }

    @Override
    public void commitReservation(Long variantId, int qty) {
        InventoryItem item = inventoryItemRepository.findByVariantId(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found"));
        item.commitReservation(qty);
        inventoryItemRepository.save(item);
        applicationEventPublisher.publishEvent(
                new InventoryUpdatedEvent(item.getProductId(), variantId, item.getAvailableQuantity())
        );
    }
}
