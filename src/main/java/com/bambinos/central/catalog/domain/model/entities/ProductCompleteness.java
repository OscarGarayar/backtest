package com.bambinos.central.catalog.domain.model.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "product_completeness")
public class ProductCompleteness{
    @Id
    @Setter(AccessLevel.NONE)
    private Long productId;
    private boolean hasVariants;
    private boolean HasPrimaryImage;
    private boolean hasStock;
    private boolean hasPrice;
    private boolean ready;

    protected ProductCompleteness(){}

    public ProductCompleteness(Long productId){
        this.productId = productId;
    }

    public void validateIsReady(){
        this.ready = this.hasVariants && this.HasPrimaryImage && this.hasStock && this.hasPrice;
    }

}
