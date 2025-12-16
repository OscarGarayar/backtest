package com.bambinos.central.catalog.interfaces.rest.resources.request;

import jakarta.validation.constraints.NotNull;

public record ChangePrimaryImageResource(
        @NotNull(message = "ImageId is required")
        Long imageId
) {}
