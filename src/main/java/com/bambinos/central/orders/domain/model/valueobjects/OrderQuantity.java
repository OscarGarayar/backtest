package com.bambinos.central.orders.domain.model.valueobjects;

import jakarta.persistence.Embeddable;

@Embeddable
public class OrderQuantity {
    private int orderQuantity;

    protected OrderQuantity() {}

    public OrderQuantity(int orderQuantity){
        if(orderQuantity < 0) throw new IllegalArgumentException("Order quantity cannot be negative");
        this.orderQuantity = orderQuantity;
    }

    public int getValue() {
        return orderQuantity;
    }
}
