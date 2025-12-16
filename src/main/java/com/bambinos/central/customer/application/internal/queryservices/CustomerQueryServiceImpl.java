package com.bambinos.central.customer.application.internal.queryservices;

import com.bambinos.central.customer.domain.model.aggregate.Customer;
import com.bambinos.central.customer.domain.services.CustomerQueryServices;
import com.bambinos.central.customer.infrastructure.persistence.jpa.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerQueryServiceImpl implements CustomerQueryServices {
    private final CustomerRepository customerRepository;

    public CustomerQueryServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return customerRepository.findById(id);
    }

    @Override
    public Optional<Customer> findByUserId(Long userId) {
        return customerRepository.findByUserId(userId);
    }

    @Override
    public Optional<List<Customer>> findAll() {
        return Optional.of(customerRepository.findAll());
    }
}
