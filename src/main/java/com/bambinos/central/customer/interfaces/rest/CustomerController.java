package com.bambinos.central.customer.interfaces.rest;

import com.bambinos.central.customer.domain.model.commands.RemoveAddressCommand;
import com.bambinos.central.customer.domain.model.commands.SetDefaultAddressCommand;
import com.bambinos.central.customer.domain.services.CustomerCommandService;
import com.bambinos.central.customer.domain.services.CustomerQueryServices;
import com.bambinos.central.customer.interfaces.rest.resources.*;
import com.bambinos.central.customer.interfaces.rest.transform.CreateAddressCommandFromResourceAssembler;
import com.bambinos.central.customer.interfaces.rest.transform.CreateCustomerCommandFromResourceAssembler;
import com.bambinos.central.customer.interfaces.rest.transform.CustomerResourceFromEntityAssembler;
import com.bambinos.central.customer.interfaces.rest.transform.UpdateCustomerCommandFromResourceAssembler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v1/customers", produces = "application/json")
public class CustomerController {
    private final CustomerCommandService customerCommandService;
    private final CustomerQueryServices customerQueryServices;

    public CustomerController(CustomerCommandService customerCommandService, CustomerQueryServices customerQueryServices) {
        this.customerCommandService = customerCommandService;
        this.customerQueryServices = customerQueryServices;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ROLE_USER')")
    public ResponseEntity<Long> createCustomer(@Valid @RequestBody CreateCustomerResource resource, HttpServletRequest request){
        var command = CreateCustomerCommandFromResourceAssembler.toCommandFromResource(resource);
        var customerId = customerCommandService.handle(command, request);
        return customerId.map(id -> new ResponseEntity<>(id, HttpStatus.CREATED))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ROLE_USER')")
    public ResponseEntity<Long> updateCustomer(@Valid @RequestBody UpdateCustomerResource resource, HttpServletRequest request){
        var command = UpdateCustomerCommandFromResourceAssembler.toCommandFromResource(resource);
        var customerId = customerCommandService.handle(command, request);
        return customerId.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/addresses/")
    @PreAuthorize("hasAnyRole('ROLE_USER')")
    public ResponseEntity<Long> addAddressToCustomer(@Valid @RequestBody CreateAddressResource resource, HttpServletRequest request){
        var command = CreateAddressCommandFromResourceAssembler.toCommandFromResource(resource);
        var addressId = customerCommandService.handle(command, request);
        return addressId.map(id -> new ResponseEntity<>(id, HttpStatus.CREATED))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PostMapping("/addresses/{addressId}")
    @PreAuthorize("hasAnyRole('ROLE_USER')")
    public ResponseEntity<Void> removeAddressFromCustomer(@PathVariable Long addressId, HttpServletRequest request){
        var command = new RemoveAddressCommand(addressId);
        customerCommandService.handle(command, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/addresses/default")
    @PreAuthorize("hasAnyRole('ROLE_USER')")
    public ResponseEntity<Void> setDefaultAddress(@Valid @RequestBody SetDefaultAddressResource resource, HttpServletRequest request){
        var command = new SetDefaultAddressCommand(resource.addressId());
        customerCommandService.handle(command, request);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('ROLE_USER')")
    @GetMapping("/me")
    public ResponseEntity<CustomerResource> getCustomer(HttpServletRequest request) {
        var userId = (Long) request.getAttribute("userId");
        var customer = customerQueryServices.findByUserId(userId);
        if (customer.isEmpty()) return ResponseEntity.notFound().build();

        var resource = CustomerResourceFromEntityAssembler.toResourceFromEntity(customer.get());
        return ResponseEntity.ok(resource);
    }

}
