package com.bambinos.central.iam.interfaces.rest.resources;

import com.bambinos.central.iam.domain.model.valueobjects.Roles;

public record UserResource(
        Long id,
        String username,
        Roles role
) {
}
