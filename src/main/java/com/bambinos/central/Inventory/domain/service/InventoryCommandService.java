package com.bambinos.central.Inventory.domain.service;

import com.bambinos.central.Inventory.domain.model.aggregates.InventoryItem;

public interface InventoryCommandService {
    InventoryItem createInventoryItem(Long productId, Long variantId, String sku);
    void increaseStock(Long variantId, int qty);
    void decreaseStock(Long variantId, int qty);

    void reserveStock(Long variantId, int qty);
    void releaseStock(Long variantId, int qty);

    void commitReservation(Long variantId, int qty);
}
