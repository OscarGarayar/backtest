package com.bambinos.central.Inventory.domain.service;

import com.bambinos.central.Inventory.domain.model.aggregates.InventoryItem;
import com.bambinos.central.Inventory.domain.model.entities.InventoryTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface InventoryQueryService {
    Optional<InventoryItem> getByVariantId(Long variantId);
    Optional<InventoryItem> getBySku(String sku);

    Page<InventoryItem> getAllInventory(int page, int size, String sortBy);

    Page<InventoryTransaction> getTransactionByInventoryItem(Long inventoryItemId, int page, int size, String sortBy);
    Page<InventoryTransaction> getTransactionByType(String type, int page, int size, String sortBy);
}
