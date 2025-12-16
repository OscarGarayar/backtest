package com.bambinos.central.customer.interfaces.rest.resources;

public record CreateAddressResource(
        String street,
        String city,
        String state,
        String zipCode,
        String country,
        Boolean isPrimary
) {
}
