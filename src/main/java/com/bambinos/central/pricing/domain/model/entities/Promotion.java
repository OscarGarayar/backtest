package com.bambinos.central.pricing.domain.model.entities;

import com.bambinos.central.pricing.domain.model.valueobjects.DateRange;
import com.bambinos.central.pricing.domain.model.valueobjects.DiscountRule;
import com.bambinos.central.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import com.bambinos.central.shared.domain.model.entities.AuditableModel;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Entity
@Table(name = "promotions")
public class Promotion extends AuditableModel {
    private String name;
    @Embedded
    private DiscountRule discountRule;
    @Embedded
    private DateRange validRange;
    @ElementCollection
    private List<Long> variantIds;
    private boolean active;
    protected Promotion() {}

    public Promotion(String name, DiscountRule discountRule, DateRange validRange) {
        this.name = name;
        this.discountRule = discountRule;
        this.validRange = validRange;
        this.active = false;
    }
    public boolean isActiveForDate(LocalDate date){
        return active && validRange.isActive(date);
    }
    public boolean appliesToVariant(Long variantId){
        return variantIds.contains(variantId);
    }
    public void activate(){
        this.active = true;
    }
    public void deactivate(){
        this.active = false;
    }
}
