package com.bambinos.central.Inventory.domain.model.aggregates;

import com.bambinos.central.Inventory.domain.model.entities.InventoryTransaction;
import com.bambinos.central.Inventory.domain.model.valueobjects.Quantity;
import com.bambinos.central.Inventory.domain.model.valueobjects.SkuCode;
import com.bambinos.central.Inventory.domain.model.valueobjects.TransactionType;
import com.bambinos.central.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import jakarta.persistence.*;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
public class InventoryItem extends AuditableAbstractAggregateRoot<InventoryItem> {
    private Long productId;
    private Long variantId;

    @Embedded
    private SkuCode skuCode;

    @Embedded
    @AttributeOverride(name = "valueQuantity", column = @Column(name = "quantity_onhand"))
    private Quantity quantityOnHand;

    @Embedded
    @AttributeOverride(name = "valueQuantity", column = @Column(name = "reserved_quantity"))
    private Quantity reservedQuantity;

    @OneToMany(mappedBy = "inventoryItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InventoryTransaction> transactions = new ArrayList<>();

    protected InventoryItem(){}

    public InventoryItem(Long productId, Long variantId, SkuCode skuCode){
        this.productId = productId;
        this.variantId = variantId;
        this.skuCode = skuCode;
        this.quantityOnHand = new Quantity(0);
        this.reservedQuantity = new Quantity(0);
    }

    public int getAvailableQuantity(){
        return quantityOnHand.getValue() - reservedQuantity.getValue();
    }

    public void increaseStock(int qty){
        this.quantityOnHand = this.quantityOnHand.add(qty);
        transactions.add(new InventoryTransaction(this, TransactionType.INBOUND, qty));
    }

    public void decreaseStock(int qty){
        if(qty > getAvailableQuantity()){
            throw new IllegalStateException("Not enough stock available");
        }
        this.quantityOnHand = this.quantityOnHand.subtract(qty);
        transactions.add(new InventoryTransaction(this, TransactionType.OUTBOUND, qty));
    }

    public void reserveStock(int qty){
        if(qty > getAvailableQuantity()){
            throw new IllegalStateException("Not enough to reserve");
        }
        this.reservedQuantity = this.reservedQuantity.add(qty);
        transactions.add(new InventoryTransaction(this, TransactionType.RESERVATION, qty));
    }

    public void releaseStock(int qty){
        if(qty > reservedQuantity.getValue()){
            throw new IllegalStateException("Cannot release more than reserved");
        }
        this.reservedQuantity = this.reservedQuantity.subtract(qty);
        transactions.add(new InventoryTransaction(this, TransactionType.RELEASE, qty));
    }

    public void commitReservation(int qty){
        if(qty > reservedQuantity.getValue()){
            throw new IllegalStateException("Cannot commit more than reserved");
        }
        this.reservedQuantity = this.reservedQuantity.subtract(qty);
        this.quantityOnHand = this.quantityOnHand.subtract(qty);
        transactions.add(new InventoryTransaction(this, TransactionType.COMMIT, qty));
    }

}
