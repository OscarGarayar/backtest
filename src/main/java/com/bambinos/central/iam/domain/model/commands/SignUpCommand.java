package com.bambinos.central.iam.domain.model.commands;

import com.bambinos.central.iam.domain.model.valueobjects.Roles;

public record SignUpCommand(
        String username,
        String email,
        String password,
        Roles role
) {
}
