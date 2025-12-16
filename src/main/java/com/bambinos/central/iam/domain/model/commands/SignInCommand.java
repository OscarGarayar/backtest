package com.bambinos.central.iam.domain.model.commands;

public record SignInCommand(
        String identifier,
        String password
) {
}
