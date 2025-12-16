package com.bambinos.central.orders.domain.model.entities;

import com.bambinos.central.Inventory.domain.model.valueobjects.Quantity;
import com.bambinos.central.orders.domain.model.aggregates.Order;
import com.bambinos.central.shared.domain.model.valueobjects.Money;
import com.bambinos.central.shared.domain.model.entities.AuditableModel;
import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
public class OrderLine extends AuditableModel {
    @ManyToOne(fetch = FetchType.LAZY)
    private Order order;

    private Long variantId;
    private String sku;

    @Embedded
    private Quantity quantity;

    @Embedded
    private Money unitPrice;

    @Embedded
    @AttributeOverride(name = "amount", column = @Column(name = "line_total"))
    private Money lineTotal;

    protected OrderLine() {}

    public OrderLine(Order order, Long variantId, String sku, Quantity quantity, Money unitPrice){
        this.order = order;
        this.variantId = variantId;
        this.sku = sku;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = unitPrice.multiply(quantity.getValue());
    }

}
