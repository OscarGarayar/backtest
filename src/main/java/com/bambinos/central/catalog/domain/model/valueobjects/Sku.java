package com.bambinos.central.catalog.domain.model.valueobjects;

import jakarta.persistence.Embeddable;
import lombok.Getter;

import java.util.Objects;

@Getter
@Embeddable
public class Sku {
    private String value;

    public Sku() {
    }

    public Sku(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("invalid SKU");
        this.value = value;
    }

    public void setValue(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("invalid SKU");
        this.value = value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Sku sku = (Sku) o;
        return Objects.equals(value, sku.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}