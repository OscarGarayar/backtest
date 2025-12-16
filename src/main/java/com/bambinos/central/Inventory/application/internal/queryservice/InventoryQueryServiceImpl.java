package com.bambinos.central.Inventory.application.internal.queryservice;

import com.bambinos.central.Inventory.domain.model.aggregates.InventoryItem;
import com.bambinos.central.Inventory.domain.model.entities.InventoryTransaction;
import com.bambinos.central.Inventory.domain.model.valueobjects.TransactionType;
import com.bambinos.central.Inventory.domain.service.InventoryQueryService;
import com.bambinos.central.Inventory.infrastructure.persistence.jpa.InventoryItemRepository;
import com.bambinos.central.Inventory.infrastructure.persistence.jpa.InventoryTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InventoryQueryServiceImpl implements InventoryQueryService {
    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;

    public InventoryQueryServiceImpl(InventoryItemRepository inventoryItemRepository, InventoryTransactionRepository inventoryTransactionRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
    }

    @Override
    public Optional<InventoryItem> getByVariantId(Long variantId) {
        return inventoryItemRepository.findByVariantId(variantId);
    }

    @Override
    public Optional<InventoryItem> getBySku(String sku) {
        return inventoryItemRepository.findBySkuCode_SkuCode(sku);
    }

    @Override
    public Page<InventoryItem> getAllInventory(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return inventoryItemRepository.findAll(pageable);
    }

    @Override
    public Page<InventoryTransaction> getTransactionByInventoryItem(Long inventoryItemId, int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return inventoryTransactionRepository.findByInventoryItemId(inventoryItemId, pageable);
    }

    @Override
    public Page<InventoryTransaction> getTransactionByType(String type, int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        TransactionType txType = TransactionType.valueOf(type.toUpperCase());
        return inventoryTransactionRepository.findByType(txType, pageable);
    }
}
