package com.bambinos.central.customer.domain.model.commands;

import com.bambinos.central.customer.domain.model.valueobject.DocumentType;

public record CreateCustomerCommand(
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        DocumentType documentType,
        String documentNumber
) {
}
