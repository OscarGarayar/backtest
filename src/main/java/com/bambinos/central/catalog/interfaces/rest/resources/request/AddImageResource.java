package com.bambinos.central.catalog.interfaces.rest.resources.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record AddImageResource(
        @NotBlank(message = "Url is required")
        String url,
        @NotBlank(message = "Image type is required")
        String type,
        @Min(value = 0, message = "Position must be non-negative")
        int position
) {
}
