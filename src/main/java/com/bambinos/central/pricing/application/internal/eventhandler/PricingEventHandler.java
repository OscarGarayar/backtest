package com.bambinos.central.pricing.application.internal.eventhandler;

import com.bambinos.central.pricing.domain.services.PricingCommandService;
import com.bambinos.central.shared.domain.model.events.VariantAvailableForSaleEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@Transactional
public class PricingEventHandler {
    private final PricingCommandService pricingCommandService;

    public PricingEventHandler(PricingCommandService pricingCommandService) {
        this.pricingCommandService = pricingCommandService;
    }

    @EventListener
    public void handleVariantAvailableForSale(VariantAvailableForSaleEvent event){
        pricingCommandService.createBasePrice(
                event.variantId(),
                event.price() != null ? event.price() : BigDecimal.ZERO
        );
    }
}
