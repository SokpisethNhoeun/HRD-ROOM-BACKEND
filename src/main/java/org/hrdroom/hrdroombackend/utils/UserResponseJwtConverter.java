package org.hrdroom.hrdroombackend.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.config.KeycloakConfig;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.enumeration.UserRole;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserResponseJwtConverter implements Converter<Jwt, UserResponse> {

    private final Keycloak adminClient;
    private final KeycloakConfig keycloakConfig;

    @Override
    public UserResponse convert(@NonNull Jwt jwt) {
        return UserResponse.builder()
                .userId(jwt.getSubject())
                .firstName(jwt.getClaimAsString("given_name"))
                .lastName(jwt.getClaimAsString("family_name"))
                .username(jwt.getClaimAsString("preferred_username"))
                .email(jwt.getClaimAsString("email"))
                .emailVerified(Boolean.TRUE.equals(jwt.getClaim("email_verified")))
                .role(extractUserRole(jwt))
                .build();
    }

    private List<String> getRoles(@NonNull Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");

        if (realmAccess == null || realmAccess.get("roles") == null) {
            return List.of();
        }

        List<?> roles = (List<?>) realmAccess.get("roles");

        return roles.stream()
                .map(Object::toString)
                .toList();
    }

    public String extractUserRole(@NonNull Jwt jwt) {
        List<String> roles = getRoles(jwt);

        if (roles.contains(UserRole.STUDENT.name().toLowerCase())) {
            return UserRole.STUDENT.name().toLowerCase();
        }

        if (roles.contains(UserRole.TEACHER.name().toLowerCase())) {
            return UserRole.TEACHER.name().toLowerCase();
        }

        return UserRole.STUDENT.name().toLowerCase();
    }

    public String extractEmail(@NonNull Jwt jwt) {
        return jwt.getClaimAsString("email");
    }

    public @Nullable User getUser(@NonNull Jwt jwt) {
        String email = extractEmail(jwt);

        if (email == null || email.isBlank()) {
            throw new RuntimeException("Email not found in JWT");
        }

        List<UserRepresentation> users = adminClient.realm(keycloakConfig.getRealm())
                .users()
                .searchByEmail(email, true);

        if (users == null || users.isEmpty()) {
            throw new RuntimeException("User not found with email: " + email);
        }

        UserRepresentation user = users.getFirst();

        return User.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .dateOfBirth(extractDateOfBirth(user))
                .address(null)
                .profileImageUrl(null)
                .isVerified(Boolean.TRUE.equals(user.isEmailVerified()))
                .email(user.getEmail())
                .role(extractUserRole(jwt))
                .username(user.getUsername())
                .createdAt(new Date(user.getCreatedTimestamp()))
                .updatedAt(new Date())
                .build();
    }

    private String extractDateOfBirth(UserRepresentation user) {
        if (user.getAttributes() == null) {
            return null;
        }

        List<String> dateOfBirth = user.getAttributes().get("birthdate");

        if (dateOfBirth == null || dateOfBirth.isEmpty()) {
            return null;
        }

        return dateOfBirth.getFirst();
    }
}