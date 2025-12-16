package com.bambinos.central.catalog.domain.model.commands;

import java.util.Map;

public record AddVariantCommand(
        Long productId,
        String sku,
        Map<String, String> attributes
) {
}
