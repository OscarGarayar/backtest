package com.bambinos.central.pricing.domain.model.valueobjects;

import jakarta.persistence.Embeddable;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Embeddable
public class DiscountRule {
    private DiscountType type;
    private BigDecimal valueDiscount;
    protected  DiscountRule() {
    }
    public DiscountRule(DiscountType type, BigDecimal valueDiscount){
        if(valueDiscount == null || valueDiscount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Discount value cannot be null or negative");

        this.type = type;
        this.valueDiscount = valueDiscount;
    }

    public BigDecimal apply(BigDecimal baseAmount){
        if(type == DiscountType.PERCENTAGE)
            return baseAmount.multiply(BigDecimal.ONE.subtract(valueDiscount.divide(BigDecimal.valueOf(100))));
        else
            return baseAmount.subtract(valueDiscount).max(BigDecimal.ZERO);
    }
}
