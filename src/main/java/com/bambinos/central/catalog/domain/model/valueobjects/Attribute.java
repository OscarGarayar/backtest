package com.bambinos.central.catalog.domain.model.valueobjects;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Setter
@Getter
@Embeddable
public class Attribute {
    private String keyAttr;
    private String valueAttr;

    public Attribute() {
    }

    public Attribute(String keyAttr, String valueAttr) {
        this.keyAttr = keyAttr;
        this.valueAttr = valueAttr;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Attribute attribute = (Attribute) o;
        return Objects.equals(keyAttr, attribute.keyAttr) && Objects.equals(valueAttr, attribute.valueAttr);
    }

    @Override
    public int hashCode() {
        return Objects.hash(keyAttr, valueAttr);
    }
}