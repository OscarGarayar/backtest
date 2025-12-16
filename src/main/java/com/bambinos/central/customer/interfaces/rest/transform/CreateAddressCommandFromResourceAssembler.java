package com.bambinos.central.customer.interfaces.rest.transform;

import com.bambinos.central.customer.domain.model.commands.CreateAddressCommand;
import com.bambinos.central.customer.interfaces.rest.resources.CreateAddressResource;

public class CreateAddressCommandFromResourceAssembler {
    public static CreateAddressCommand toCommandFromResource(CreateAddressResource resource){
        return new CreateAddressCommand(
                resource.street(),
                resource.city(),
                resource.state(),
                resource.zipCode(),
                resource.country(),
                resource.isPrimary()
        );
    }
}
