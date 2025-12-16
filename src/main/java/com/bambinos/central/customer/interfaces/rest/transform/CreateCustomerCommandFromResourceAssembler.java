package com.bambinos.central.customer.interfaces.rest.transform;

import com.bambinos.central.customer.domain.model.commands.CreateCustomerCommand;
import com.bambinos.central.customer.domain.model.valueobject.DocumentType;
import com.bambinos.central.customer.interfaces.rest.resources.CreateCustomerResource;

public class CreateCustomerCommandFromResourceAssembler {
    public static CreateCustomerCommand toCommandFromResource(CreateCustomerResource resource) {
        return new CreateCustomerCommand(
                resource.firstName(),
                resource.lastName(),
                resource.email(),
                resource.phoneNumber(),
                DocumentType.valueOf(resource.documentType()),
                resource.documentNumber()
        );
    }
}
