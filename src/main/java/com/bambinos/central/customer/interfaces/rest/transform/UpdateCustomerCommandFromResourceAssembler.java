package com.bambinos.central.customer.interfaces.rest.transform;

import com.bambinos.central.customer.domain.model.commands.UpdateCustomerCommand;
import com.bambinos.central.customer.interfaces.rest.resources.UpdateCustomerResource;

public class UpdateCustomerCommandFromResourceAssembler {
    public static UpdateCustomerCommand toCommandFromResource(UpdateCustomerResource resource){
        return new UpdateCustomerCommand(
                resource.firstName(),
                resource.lastName(),
                resource.email(),
                resource.phoneNumber()
        );
    }
}
