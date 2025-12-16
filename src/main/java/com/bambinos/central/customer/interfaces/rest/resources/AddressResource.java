package com.bambinos.central.customer.interfaces.rest.resources;

public record AddressResource(
        Long id,
        String street,
        String city,
        String state,
        String zipCode,
        String country,
        Boolean isDefault
) {
}
