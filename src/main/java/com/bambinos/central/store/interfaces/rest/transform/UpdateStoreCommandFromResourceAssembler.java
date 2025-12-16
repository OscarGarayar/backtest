package com.bambinos.central.store.interfaces.rest.transform;

import com.bambinos.central.store.domain.model.commands.UpdateStoreCommand;
import com.bambinos.central.store.interfaces.rest.resources.request.UpdateStoreResource;

public class UpdateStoreCommandFromResourceAssembler {

    public static UpdateStoreCommand toCommandFromResource(Long storeId, UpdateStoreResource resource) {
        return new UpdateStoreCommand(
                storeId,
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

