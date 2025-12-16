package com.bambinos.central.customer.interfaces.rest.resources;

import java.util.List;

public record CustomerResource(
        Long id,
        String fullName,
        String documentType,
        String documentNumber,
        String email,
        String phoneNumber,
        List<AddressResource> addresses
) {
}
