package com.bambinos.central.store.interfaces.rest.transform;

import com.bambinos.central.store.domain.model.commands.CreateStoreCommand;
import com.bambinos.central.store.interfaces.rest.resources.request.CreateStoreResource;

public class CreateStoreCommandFromResourceAssembler {

    public static CreateStoreCommand toCommandFromResource(CreateStoreResource resource) {
        return new CreateStoreCommand(
                resource.name(),
                resource.street(),
                resource.city(),
                resource.state(),
                resource.postalCode(),
                resource.country(),
                resource.phoneNumber(),
                resource.email(),
                resource.businessHours(),
                resource.description()
        );
    }
}

