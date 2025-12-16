package com.bambinos.central.pricing.application.internal.queryservice;

import com.bambinos.central.pricing.domain.model.aggregates.Price;
import com.bambinos.central.pricing.domain.model.entities.Promotion;
import com.bambinos.central.pricing.domain.services.PricingQueryService;
import com.bambinos.central.pricing.infrastructure.persistence.jpa.PriceRepository;
import com.bambinos.central.pricing.infrastructure.persistence.jpa.PromotionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PricingQueryServiceImpl implements PricingQueryService {

    private final PriceRepository priceRepository;
    private final PromotionRepository promotionRepository;

    public PricingQueryServiceImpl(PriceRepository priceRepository, PromotionRepository promotionRepository) {
        this.priceRepository = priceRepository;
        this.promotionRepository = promotionRepository;
    }

    @Override
    public Optional<Price> getPriceByVariant(Long variantId) {
        return priceRepository.findByVariantId(variantId);
    }

    @Override
    public Page<Price> getAllActivePrices(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return priceRepository.findByActiveTrue(pageable);
    }

    @Override
    public Page<Promotion> getActivePromotions(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Page<Promotion> promotionPage = promotionRepository.findAll(pageable);
        List<Promotion> activePromotions = promotionPage.getContent().stream()
                .filter(p -> p.isActiveForDate(LocalDate.now()))
                .toList();
        return new PageImpl<>(activePromotions, pageable, promotionPage.getTotalElements());
    }
}
