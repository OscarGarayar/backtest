package com.bambinos.central.Inventory.infrastructure.persistence.jpa;

import com.bambinos.central.Inventory.domain.model.entities.InventoryTransaction;
import com.bambinos.central.Inventory.domain.model.valueobjects.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    Page<InventoryTransaction> findByInventoryItemId(Long inventoryItemId, Pageable pageable);
    Page<InventoryTransaction> findByType(TransactionType type, Pageable pageable);
}