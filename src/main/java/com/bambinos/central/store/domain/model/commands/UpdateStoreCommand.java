package com.bambinos.central.store.domain.model.commands;

public record UpdateStoreCommand(
        Long storeId,
        String name,
        String street,
        String city,
        String state,
        String postalCode,
        String country,
        String phoneNumber,
        String email,
        String businessHours,
        String description
) {
}

