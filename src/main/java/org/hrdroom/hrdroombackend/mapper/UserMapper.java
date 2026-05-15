package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.response.keycloak.KeycloakUserInfoResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "role", source = "roleId")
    UserResponse toUserResponse(User user);

    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "fullName", source = "name")
    @Mapping(target = "isVerified", source = "emailVerified")
    @Mapping(target = "dob", source = "birthdate")
    @Mapping(target = "profileImage", source = "profileImageUrl")
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "activeAcademicYearId", ignore = true)
    UserResponse toUserResponse(KeycloakUserInfoResponse keycloakUserInfoResponse);

    User toUser(UserResponse userResponse);
}
