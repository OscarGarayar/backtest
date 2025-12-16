package com.bambinos.central.Inventory.domain.model.entities;

import com.bambinos.central.Inventory.domain.model.aggregates.InventoryItem;
import com.bambinos.central.Inventory.domain.model.valueobjects.Quantity;
import com.bambinos.central.Inventory.domain.model.valueobjects.TransactionType;
import com.bambinos.central.shared.domain.model.entities.AuditableModel;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Entity
public class InventoryTransaction extends AuditableModel {
    @ManyToOne(fetch = FetchType.LAZY)
    private InventoryItem inventoryItem;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @Embedded
    private Quantity quantity;
    private LocalDateTime timestamp;

    protected InventoryTransaction(){}

    public InventoryTransaction(InventoryItem inventoryItem, TransactionType type, int qty) {
        this.inventoryItem = inventoryItem;
        this.type = type;
        this.quantity = new Quantity(qty);
        this.timestamp = LocalDateTime.now();
    }
}
