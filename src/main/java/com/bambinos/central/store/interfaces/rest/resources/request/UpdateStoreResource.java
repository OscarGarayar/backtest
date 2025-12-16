package com.bambinos.central.store.interfaces.rest.resources.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateStoreResource(
        @Size(max = 100, message = "Store name must not exceed 100 characters")
        String name,

        String street,

        String city,

        String state,

        String postalCode,

        String country,

        String phoneNumber,

        @Email(message = "Email must be valid")
        String email,

        String businessHours,

        @Size(max = 500, message = "Description must not exceed 500 characters")
        String description
) {
}

