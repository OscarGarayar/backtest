package com.bambinos.central.Inventory.interfaces.rest.resources.response;

import java.time.LocalDateTime;

public record InventoryTransactionResource(
        Long id,
        String type,
        int quantity,
        LocalDateTime timestamp
) {
}
