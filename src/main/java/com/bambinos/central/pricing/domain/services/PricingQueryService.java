package com.bambinos.central.pricing.domain.services;

import com.bambinos.central.pricing.domain.model.aggregates.Price;
import com.bambinos.central.pricing.domain.model.entities.Promotion;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface PricingQueryService {
    Optional<Price> getPriceByVariant(Long variantId);
    Page<Price> getAllActivePrices(int page, int size, String sortBy);
    Page<Promotion> getActivePromotions(int page, int size, String sortBy);
}
