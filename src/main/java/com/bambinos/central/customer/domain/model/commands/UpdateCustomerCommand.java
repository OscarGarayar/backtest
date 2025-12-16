package com.bambinos.central.customer.domain.model.commands;

public record UpdateCustomerCommand(
        String firstName,
        String lastName,
        String email,
        String phoneNumber
) {
}
