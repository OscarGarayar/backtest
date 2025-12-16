package com.bambinos.central.store.interfaces.rest.resources.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateStoreResource(
        @NotBlank(message = "Store name is required")
        @Size(max = 100, message = "Store name must not exceed 100 characters")
        String name,

        @NotBlank(message = "Street is required")
        String street,

        @NotBlank(message = "City is required")
        String city,

        String state,

        @NotBlank(message = "Postal code is required")
        String postalCode,

        @NotBlank(message = "Country is required")
        String country,

        @NotBlank(message = "Phone number is required")
        String phoneNumber,

        @Email(message = "Email must be valid")
        String email,

        String businessHours,

        @Size(max = 500, message = "Description must not exceed 500 characters")
        String description
) {
}

