package com.bambinos.central.Inventory.domain.model.valueobjects;

import jakarta.persistence.Embeddable;

@Embeddable
public class Quantity {
    private int valueQuantity;
    protected Quantity() {}
    public Quantity(int value){
        if(value<0) throw new IllegalArgumentException("Quantity cannot be negative");
        this.valueQuantity = value;
    }
    public int getValue() {
        return valueQuantity;
    }

    public Quantity add(int amount){
        return new Quantity(this.valueQuantity + amount);
    }

    public Quantity subtract(int amount) {
        if(amount > this.valueQuantity){
            throw new IllegalArgumentException("Not enough quantity available");
        }
        return new Quantity(this.valueQuantity - amount);
    }
}
