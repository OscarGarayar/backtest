package com.bambinos.central.iam.interfaces.acl;

import com.bambinos.central.iam.domain.model.aggregates.User;
import com.bambinos.central.iam.domain.model.commands.SignUpCommand;
import com.bambinos.central.iam.domain.model.queries.GetUserByIdQuery;
import com.bambinos.central.iam.domain.model.queries.GetUserByUsernameQuery;
import com.bambinos.central.iam.domain.model.valueobjects.Roles;
import com.bambinos.central.iam.domain.services.UserCommandService;
import com.bambinos.central.iam.domain.services.UserQueryService;
import com.bambinos.central.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;

@Component
public class IamContextFacade {
    private final UserCommandService userCommandService;
    private final UserQueryService userQueryService;

    public IamContextFacade(UserCommandService userCommandService,
                            UserQueryService userQueryService) {
        this.userCommandService = userCommandService;
        this.userQueryService = userQueryService;
    }

    public Long createUser(String username, String email ,String password, Roles role) {
        var signUpCommand = new SignUpCommand(username, email, password, role);
        var result = userCommandService.handle(signUpCommand);
        return result.map(AuditableAbstractAggregateRoot::getId).orElse(0L);
    }

    public Long fetchUserIdByUsername(String username) {
        var query = new GetUserByUsernameQuery(username);
        return userQueryService.handle(query).map(AuditableAbstractAggregateRoot::getId).orElse(0L);
    }

    public String fetchUsernameByUserId(Long userId) {
        var query = new GetUserByIdQuery(userId);
        return userQueryService.handle(query).map(User::getUsername).orElse(Strings.EMPTY);
    }

    public boolean isValidUserWithRole(Long userId, Roles expectedRole){
        var query = new GetUserByIdQuery(userId);
        return userQueryService.handle(query)
                .filter(user -> user.getRole() == expectedRole && user.isActive())
                .isPresent();
    }

}