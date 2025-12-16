package com.bambinos.central.customer.interfaces.rest.transform;

import com.bambinos.central.customer.domain.model.aggregate.Customer;
import com.bambinos.central.customer.interfaces.rest.resources.AddressResource;
import com.bambinos.central.customer.interfaces.rest.resources.CustomerResource;

public class CustomerResourceFromEntityAssembler {
    public static CustomerResource toResourceFromEntity(Customer entity){
        var addresses = entity.getAddresses().stream()
                .map(a -> new AddressResource(
                        a.getId(),
                        a.getStreet(),
                        a.getCity(),
                        a.getState(),
                        a.getPostalCode(),
                        a.getCountry(),
                        a.isDefault()
                ))
                .toList();
        return new CustomerResource(
                entity.getId(),
                entity.getFullName().getFullName(),
                entity.getDocumentIdent().getDocumentType().toString(),
                entity.getDocumentIdent().getNumber(),
                entity.getContactInfo().getEmail(),
                entity.getContactInfo().getPhone(),
                addresses
        );
    }
}
