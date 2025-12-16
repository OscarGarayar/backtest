package com.bambinos.central.customer.application.internal.commandservices;

import com.bambinos.central.customer.domain.model.aggregate.Customer;
import com.bambinos.central.customer.domain.model.commands.*;
import com.bambinos.central.customer.domain.model.entity.Address;
import com.bambinos.central.customer.domain.services.CustomerCommandService;
import com.bambinos.central.customer.infrastructure.persistence.jpa.AddressRepository;
import com.bambinos.central.customer.infrastructure.persistence.jpa.CustomerRepository;
import com.bambinos.central.shared.interfaces.acl.TokenContextFacade;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomerCommandServiceImpl implements CustomerCommandService {

    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;
    private final TokenContextFacade tokenContextFacade;

    public CustomerCommandServiceImpl(CustomerRepository customerRepository, AddressRepository addressRepository, TokenContextFacade tokenContextFacade) {
        this.customerRepository = customerRepository;
        this.addressRepository = addressRepository;
        this.tokenContextFacade = tokenContextFacade;
    }

    @Override
    public Optional<Long> handle(CreateCustomerCommand command, HttpServletRequest request) {
        Long userId = Optional.ofNullable(tokenContextFacade.extractUserIdFromToken(request))
                .orElseThrow(() -> new IllegalArgumentException("User ID is missing in token"));
        customerRepository.findByUserId(userId)
                .ifPresent(c -> { throw new IllegalArgumentException("Customer already exists"); });
        Customer customer = new Customer(command, userId);
        customerRepository.save(customer);
        return Optional.of(customer.getId());
    }

    @Override
    public Optional<Long> handle(CreateAddressCommand command, HttpServletRequest request) {
        Long userId = tokenContextFacade.extractUserIdFromToken(request);
        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Customer does not exist"));
        Address address = new Address(command, customer);
        customer.addAddress(address);
        customerRepository.save(customer);
        return Optional.of(address.getId());
    }

    @Override
    public Optional<Long> handle(UpdateCustomerCommand command, HttpServletRequest request) {
        Long userId = tokenContextFacade.extractUserIdFromToken(request);
        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Customer does not exist"));
        customer.update(command);
        customerRepository.save(customer);
        return Optional.of(customer.getId());
    }

    @Override
    public void handle(RemoveAddressCommand command, HttpServletRequest request) {
        Customer customer = getCustomerFromRequest(request);
        Address address = getCustomerAddress(command.addressId(), customer);

        customer.removeAddress(address);
        customerRepository.save(customer);
    }

    @Override
    public void handle(SetDefaultAddressCommand command, HttpServletRequest request) {
        Customer customer = getCustomerFromRequest(request);
        Address address = getCustomerAddress(command.addressId(), customer);

        customer.setDefaultAddress(address);
        customerRepository.save(customer);
    }

    private Customer getCustomerFromRequest(HttpServletRequest request) {
        Long userId = tokenContextFacade.extractUserIdFromToken(request);
        return customerRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Customer does not exist"));
    }

    private Address getCustomerAddress(Long addressId, Customer customer) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new IllegalArgumentException("Address does not exist"));
        if (!address.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("Address does not belong to the customer");
        }
        return address;
    }


}
