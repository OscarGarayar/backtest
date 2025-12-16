package com.bambinos.central.store.interfaces.rest.resources.response;

public record StoreResource(
        Long id,
        String name,
        String street,
        String city,
        String state,
        String postalCode,
        String country,
        String fullAddress,
        String phoneNumber,
        String email,
        String businessHours,
        String status,
        String description
) {
}

