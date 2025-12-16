package com.bambinos.central.pricing.interfaces.rest.transform;

import com.bambinos.central.pricing.domain.model.aggregates.Price;
import com.bambinos.central.pricing.domain.model.entities.Promotion;
import com.bambinos.central.pricing.interfaces.rest.resources.request.PromotionResource;
import com.bambinos.central.pricing.interfaces.rest.resources.response.PriceResource;

public class PricingResourceAssembler {
    public static PriceResource toResource(Price entity) {
        return new PriceResource(
                entity.getId(),
                entity.getVariantId(),
                entity.getBasePrice().getAmount(),
                entity.getFinalPrice().getAmount(),
                entity.isActive()
        );
    }

    public static PromotionResource toResource(Promotion entity) {
        return new PromotionResource(
                entity.getId(),
                entity.getName(),
                entity.getDiscountRule().getType().name(),
                entity.getDiscountRule().getValueDiscount(),
                entity.getValidRange().getStartDate(),
                entity.getValidRange().getEndDate(),
                entity.getVariantIds()
        );
    }
}
