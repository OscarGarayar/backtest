package com.bambinos.central.iam.domain.services;

import com.bambinos.central.iam.domain.model.aggregates.User;
import com.bambinos.central.iam.domain.model.queries.GetAllUsersQuery;
import com.bambinos.central.iam.domain.model.queries.GetUserByEmailQuery;
import com.bambinos.central.iam.domain.model.queries.GetUserByIdQuery;
import com.bambinos.central.iam.domain.model.queries.GetUserByUsernameQuery;

import java.util.List;
import java.util.Optional;

public interface UserQueryService {
    List<User> handle(GetAllUsersQuery query);
    Optional<User> handle(GetUserByEmailQuery query);
    Optional<User> handle(GetUserByIdQuery query);
    Optional<User> handle(GetUserByUsernameQuery query);
}
