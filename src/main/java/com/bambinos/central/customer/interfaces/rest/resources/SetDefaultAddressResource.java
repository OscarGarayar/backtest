package com.bambinos.central.customer.interfaces.rest.resources;

import jakarta.validation.constraints.NotNull;

public record SetDefaultAddressResource(
        @NotNull Long addressId
) {
}
