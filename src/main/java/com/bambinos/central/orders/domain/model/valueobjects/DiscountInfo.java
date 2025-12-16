package com.bambinos.central.orders.domain.model.valueobjects;

import jakarta.persistence.Embeddable;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Embeddable
public class DiscountInfo {
    private String couponCode;
    private BigDecimal discountAmount;

    protected DiscountInfo() {}

    public DiscountInfo(String couponCode, BigDecimal discountAmount) {
        this.couponCode = couponCode;
        this.discountAmount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
    }

    public static DiscountInfo noDiscount() {
        return new DiscountInfo(null, BigDecimal.ZERO);
    }

    public boolean hasDiscount() {
        return couponCode != null && discountAmount.compareTo(BigDecimal.ZERO) > 0;
    }
}

