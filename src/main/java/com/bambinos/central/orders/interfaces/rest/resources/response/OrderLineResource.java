package com.bambinos.central.orders.interfaces.rest.resources.response;

import java.math.BigDecimal;

public record OrderLineResource(
        Long id,
        Long variantId,
        String sku,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
