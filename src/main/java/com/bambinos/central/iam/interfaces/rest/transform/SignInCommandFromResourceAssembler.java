package com.bambinos.central.iam.interfaces.rest.transform;


import com.bambinos.central.iam.domain.model.commands.SignInCommand;
import com.bambinos.central.iam.interfaces.rest.resources.SignInResource;

public class SignInCommandFromResourceAssembler {
    public static SignInCommand toCommandFromResource(SignInResource signInresource) {
        return new SignInCommand(
                signInresource.identifier(),
                signInresource.password()
        );
    }
}
