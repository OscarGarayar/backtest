package com.bambinos.central.shared.domain.model.events;

import java.math.BigDecimal;

public record VariantAvailableForSaleEvent(
        Long productId,
        Long variantId,
        String sku,
        BigDecimal price
) {
}
