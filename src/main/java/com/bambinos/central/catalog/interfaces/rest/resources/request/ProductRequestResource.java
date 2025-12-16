package com.bambinos.central.catalog.interfaces.rest.resources.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductRequestResource(
        @NotBlank(message="Name is required")
        @Size(min = 3, max = 100)
        String name,
        @Size(max = 500)
        String description,
        Long categoryId

) {
}
