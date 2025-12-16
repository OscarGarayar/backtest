package com.bambinos.central.orders.domain.model.valueobjects;

import jakarta.persistence.Embeddable;

@Embeddable
public class OrderNumber {
    private String orderNumberValue;

    protected OrderNumber(){}

    public OrderNumber(String orderNumberValue) {
        if(orderNumberValue == null || orderNumberValue.isBlank()) throw new IllegalArgumentException("Order number cannot be null or blank");
        this.orderNumberValue = orderNumberValue;
    }
    public String getValue() {
        return orderNumberValue;
    }
}
