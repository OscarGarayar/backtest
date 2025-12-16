package com.bambinos.central.customer.domain.services;

import com.bambinos.central.customer.domain.model.commands.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Optional;

public interface CustomerCommandService {
    Optional<Long> handle(CreateCustomerCommand command, HttpServletRequest request);
    Optional<Long> handle(CreateAddressCommand command, HttpServletRequest request);
    Optional<Long> handle(UpdateCustomerCommand command, HttpServletRequest request);
    void handle(RemoveAddressCommand command, HttpServletRequest request);
    void handle(SetDefaultAddressCommand command, HttpServletRequest request);
}
