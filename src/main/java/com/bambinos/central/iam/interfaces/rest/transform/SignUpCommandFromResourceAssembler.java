package com.bambinos.central.iam.interfaces.rest.transform;

import com.bambinos.central.iam.domain.model.commands.SignUpCommand;
import com.bambinos.central.iam.interfaces.rest.resources.SignUpResource;

public class SignUpCommandFromResourceAssembler {
    public static SignUpCommand toCommandFromResource(SignUpResource resource){
        return new SignUpCommand(
                resource.username(),
                resource.email(),
                resource.password(),
                resource.role()
        );
    }
}
