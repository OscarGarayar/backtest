package com.bambinos.central.customer.interfaces.rest.resources;

public record UpdateCustomerResource(
        String firstName,
        String lastName,
        String email,
        String phoneNumber
) {
}
