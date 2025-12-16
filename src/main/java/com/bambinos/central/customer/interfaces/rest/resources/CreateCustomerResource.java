package com.bambinos.central.customer.interfaces.rest.resources;

public record CreateCustomerResource(
        String firstName,
        String lastName,
        String documentType,
        String documentNumber,
        String email,
        String phoneNumber
) {
}
