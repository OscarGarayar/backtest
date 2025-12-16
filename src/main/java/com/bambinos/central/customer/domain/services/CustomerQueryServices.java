package com.bambinos.central.customer.domain.services;

import com.bambinos.central.customer.domain.model.aggregate.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerQueryServices {
    Optional<Customer> findById(Long id);
    Optional<Customer> findByUserId(Long userId);
    Optional<List<Customer>> findAll();
}
