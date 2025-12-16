package com.bambinos.central.customer.domain.model.commands;

public record CreateAddressCommand(
        String street,
        String city,
        String state,
        String postalCode,
        String country,
        boolean isDefault
) {
}
