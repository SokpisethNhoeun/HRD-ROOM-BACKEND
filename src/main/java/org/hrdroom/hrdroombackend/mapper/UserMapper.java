package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.response.keycloak.KeycloakUserInfoResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "activeAcademicYearId.academicYearId", source = "academicYearId")
    @Mapping(target = "profileImageUrl", source = "profileImage")
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "classroom", ignore = true)
    UserResponse toUserResponse(User user);

    @Mapping(target = "isVerified", source = "emailVerified")
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "activeAcademicYearId", ignore = true)
    @Mapping(target = "classroom", ignore = true)
    UserResponse toUserResponse(KeycloakUserInfoResponse keycloakUserInfoResponse);

    @Mapping(target = "academicYearId", source = "activeAcademicYearId.academicYearId")
    @Mapping(target = "profileImage", source = "profileImageUrl")
    User toUser(UserResponse userResponse);
}
