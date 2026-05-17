package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.response.keycloak.KeycloakUserInfoResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "activeAcademicYearId.academicYearId", source = "academicYearId")
    @Mapping(target = "role", source = "roleId")
    UserResponse toUserResponse(User user);

    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "isVerified", source = "emailVerified")
    @Mapping(target = "profileImage", source = "profileImageUrl")
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "activeAcademicYearId", ignore = true)
    UserResponse toUserResponse(KeycloakUserInfoResponse keycloakUserInfoResponse);


    @Mapping(target = "academicYearId", source = "activeAcademicYearId.academicYearId")
    User toUser(UserResponse userResponse);
}
