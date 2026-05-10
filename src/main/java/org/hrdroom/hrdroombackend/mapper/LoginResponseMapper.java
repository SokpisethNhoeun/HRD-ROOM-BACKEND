package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.response.LoginResponse;
import org.hrdroom.hrdroombackend.model.response.keycloak.KeycloakTokenResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LoginResponseMapper {
    LoginResponse toLoginResponse(KeycloakTokenResponse keycloakTokenResponse);
}
