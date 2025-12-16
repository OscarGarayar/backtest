package com.bambinos.central.pricing.application.internal.commandservice;

import com.bambinos.central.pricing.domain.model.aggregates.Price;
import com.bambinos.central.pricing.domain.services.PricingCommandService;
import com.bambinos.central.pricing.infrastructure.persistence.jpa.PriceRepository;
import com.bambinos.central.pricing.infrastructure.persistence.jpa.PromotionRepository;
import com.bambinos.central.shared.domain.model.events.PriceActivatedEvent;
import com.bambinos.central.shared.domain.model.events.PriceDeactivatedEvent;
import com.bambinos.central.shared.domain.model.valueobjects.Money;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class PricingCommandServiceImpl implements PricingCommandService {

    private final PriceRepository priceRepository;
    private final PromotionRepository promotionRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    public PricingCommandServiceImpl(PriceRepository priceRepository, PromotionRepository promotionRepository, ApplicationEventPublisher applicationEventPublisher) {
        this.priceRepository = priceRepository;
        this.promotionRepository = promotionRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public Price createBasePrice(Long variantId, BigDecimal amount) {
        Money money = new Money(amount != null ? amount : BigDecimal.ZERO);
        Price price = new Price(variantId, money);
        return priceRepository.save(price);
    }

    @Override
    public Price updatePrice(Long variantId, BigDecimal newAmount) {
        Price price = priceRepository.findByVariantId(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Price not found"));
        price.updatedBasePrice(new Money(newAmount));
        return priceRepository.save(price);
    }

    @Override
    public void applyPromotionToVariants(Long promotionId, List<Long> variantIds) {
        var promotion = promotionRepository.findById(promotionId)
                .orElseThrow(() -> new IllegalArgumentException("Promotion not found"));
        for(Long variantId : variantIds){
            priceRepository.findByVariantId(variantId).ifPresent(price -> {
                price.applyDiscount(
                        promotion.getDiscountRule(),
                        promotion.getValidRange()
                );
                priceRepository.save(price);
            });
        }
    }

    @Override
    public void deactivatePrice(Long variantId) {
        priceRepository.findByVariantId(variantId).ifPresent(price -> {
            price.deactivate();
            priceRepository.save(price);
            applicationEventPublisher.publishEvent(new PriceDeactivatedEvent(variantId));
        });
    }

    @Override
    public void activatePrice(Long variantId) {
        priceRepository.findByVariantId(variantId).ifPresent(price -> {
            price.activate();
            priceRepository.save(price);
            applicationEventPublisher.publishEvent(new PriceActivatedEvent(variantId));
        });
    }

}
