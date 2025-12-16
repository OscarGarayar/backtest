package com.bambinos.central.catalog.interfaces.rest.resources.request;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryResource(
        @NotBlank(message = "Name is required")
        String name,
        Long parentId
) {
}
