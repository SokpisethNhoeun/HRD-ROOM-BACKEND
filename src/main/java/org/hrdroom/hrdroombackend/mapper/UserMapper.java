package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.response.keycloak.KeycloakUserInfoResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toUserResponse(User user);
    User toUser(UserResponse userResponse);
    UserResponse toUserResponse(KeycloakUserInfoResponse keycloakUserInfoResponse);
}
