package com.bambinos.central.catalog.interfaces.rest.transform;

import com.bambinos.central.catalog.domain.model.commands.AddVariantCommand;
import com.bambinos.central.catalog.interfaces.rest.resources.request.AddVariantResource;

public class AddVariantCommandFromResourceAssembler {
    public static AddVariantCommand toCommand(Long productId, AddVariantResource resource) {
        return new AddVariantCommand(
                productId,
                resource.sku(),
                resource.attributes()
        );
    }
}
