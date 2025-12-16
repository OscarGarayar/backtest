package com.bambinos.central.Inventory.infrastructure.persistence.jpa;

import com.bambinos.central.Inventory.domain.model.aggregates.InventoryItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    Optional<InventoryItem> findByVariantId(Long variantId);
    Optional<InventoryItem> findBySkuCode_SkuCode(String sku);
    Page<InventoryItem> findAll(Pageable pageable);
}
