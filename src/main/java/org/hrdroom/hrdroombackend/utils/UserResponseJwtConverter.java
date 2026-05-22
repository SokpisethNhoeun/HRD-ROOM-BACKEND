package org.hrdroom.hrdroombackend.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.config.KeycloakConfig;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.exception.UnAuthorizedAccessException;
import org.hrdroom.hrdroombackend.model.entity.AcademicYear;
import org.hrdroom.hrdroombackend.model.response.ActiveAcademicYearResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.enumeration.UserRole;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserResponseJwtConverter implements Converter<Jwt, UserResponse> {

    private final Keycloak adminClient;
    private final KeycloakConfig keycloakConfig;
    private final JwtDecoder jwtDecoder;

    @Override
    public UserResponse convert(@NonNull Jwt jwt) {
        return UserResponse.builder()
                .userId(UUID.fromString(jwt.getSubject()))
                .email(jwt.getClaimAsString("email"))
                .isVerified(Boolean.TRUE.equals(jwt.getClaim("email_verified")))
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

        if (roles.contains(UserRole.STUDENT.getValue().toLowerCase())) {
            return UserRole.STUDENT.getValue().toLowerCase();
        }

        if (roles.contains("instructor") || roles.contains(UserRole.TEACHER.getValue().toLowerCase())) {
            return UserRole.TEACHER.getValue().toLowerCase();
        }

        return UserRole.STUDENT.getValue().toLowerCase();
    }

    public String extractEmail(@NonNull Jwt jwt) {
        return jwt.getClaimAsString("email");
    }

    public @Nullable User getUser(@NonNull Jwt jwt) {
        String email = extractEmail(jwt);

        if (email == null || email.isBlank()) {
            throw new UnAuthorizedAccessException("Email not found in JWT");
        }

        List<UserRepresentation> users = adminClient.realm(keycloakConfig.getRealm())
                .users()
                .searchByEmail(email, true);

        if (users == null || users.isEmpty()) {
            throw new ResourceNotFoundException("User not found with email: " + email);
        }

        UserRepresentation user = users.getFirst();

        return User.builder()
                .userId(UUID.fromString(user.getId()))
                .birthdate(extractDateOfBirth(user))
                .address(null)
                .profileImage(null)
                .isVerified(Boolean.TRUE.equals(user.isEmailVerified()))
                .email(user.getEmail())
//                .roleId(extractUserRole(jwt))
                .createdAt(jwt.getIssuedAt())
                .updatedAt(Instant.now())
                .build();
    }

    public UUID extractUserId(String token) {
        return UUID.fromString(jwtDecoder.decode(token).getClaimAsString("sub"));
    }

    public UUID extractAcademicYearId(String token){
        return UUID.fromString(jwtDecoder.decode(token).getClaimAsString("academic_year_id"));
    }

    public AcademicYear extractAcademicYear(String token){

        Jwt jwt = jwtDecoder.decode(token);

        String id = jwt.getClaimAsString("activeAcademicYearId");
        if (id == null) id = jwt.getClaimAsString("academic_year_id");
        if (id == null) id = jwt.getClaimAsString("academicYearId");
        
        if (id == null) return null;

        String gen = jwt.getClaimAsString("generation");
        String name = jwt.getClaimAsString("academicYearName");
        if (name == null) name = jwt.getClaimAsString("academic_year_name");

        return AcademicYear.builder()
                .academicYearId(UUID.fromString(id))
                .generation(gen != null ? Long.parseLong(gen) : null)
                .name(name)
                .build();
    }

    private LocalDate extractDateOfBirth(UserRepresentation user) {
        if (user.getAttributes() == null) {
            return null;
        }

        List<String> dateOfBirth = user.getAttributes().get("birthdate");

        if (dateOfBirth == null || dateOfBirth.isEmpty()) {
            return null;
        }

        try {
            return LocalDate.parse(dateOfBirth.getFirst());
        } catch (Exception e) {
            log.error("Error parsing date of birth: {}", dateOfBirth.getFirst());
            return null;
        }
    }
}