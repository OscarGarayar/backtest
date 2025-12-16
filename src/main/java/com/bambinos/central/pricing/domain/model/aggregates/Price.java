package com.bambinos.central.pricing.domain.model.aggregates;

import com.bambinos.central.pricing.domain.model.valueobjects.DateRange;
import com.bambinos.central.pricing.domain.model.valueobjects.DiscountRule;
import com.bambinos.central.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import com.bambinos.central.shared.domain.model.valueobjects.Money;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Entity
@Table(name = "prices")
public class Price extends AuditableAbstractAggregateRoot<Price> {
    private Long variantId;
    @Embedded
    private Money basePrice;
    @Embedded
    private DiscountRule discountRule;
    @Embedded
    private DateRange validRange;
    private boolean active;

    protected Price() {}

    public Price(Long variantId, Money basePrice){
        this.variantId = variantId;
        this.basePrice = basePrice;
        this.active = false;
    }

    public void applyDiscount(DiscountRule discountRule, DateRange validRange){
        this.discountRule = discountRule;
        this.validRange = validRange;
    }

    public Money getFinalPrice(){
        if(discountRule == null || validRange == null) return basePrice;
        if(!validRange.isActive(LocalDate.now())) return basePrice;

        BigDecimal discounted = discountRule.apply(basePrice.getAmount());
        return new Money(discounted);
    }

    public void updatedBasePrice(Money newPrice){
        if(newPrice.getAmount().compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Price cannot be negative");
        this.basePrice = newPrice;
    }

    public void activate(){
        if(basePrice.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Cannot activate price: base price must be greater than zero");
        }
        this.active = true;
    }
    public void deactivate(){
        this.active = false;
    }

}
