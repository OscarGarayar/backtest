package com.bambinos.central.pricing.interfaces.rest.resources.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PromotionResource(
        Long id,
        String name,
        String discountType,
        BigDecimal discountValue,
        LocalDate startDate,
        LocalDate endDate,
        List<Long> variantIds
) {
}
