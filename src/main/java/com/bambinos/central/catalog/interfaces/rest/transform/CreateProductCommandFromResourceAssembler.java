package com.bambinos.central.catalog.interfaces.rest.transform;

import com.bambinos.central.catalog.domain.model.commands.CreateProductCommand;
import com.bambinos.central.catalog.interfaces.rest.resources.request.ProductRequestResource;

public class CreateProductCommandFromResourceAssembler {
    public static CreateProductCommand toCommand(ProductRequestResource resource) {
        return new CreateProductCommand(
                resource.name(),
                resource.description(),
                resource.categoryId()
        );
    }
}
