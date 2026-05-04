package org.hrdroom.hrdroombackend.service.impl;

import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.config.KeycloakConfig;
import org.hrdroom.hrdroombackend.exception.*;
import org.hrdroom.hrdroombackend.model.enumeration.*;
import org.hrdroom.hrdroombackend.model.request.auth.*;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.enumeration.OTP_ACTION;
import org.hrdroom.hrdroombackend.model.enumeration.UserRole;
import org.hrdroom.hrdroombackend.model.response.LoginResponse;
import org.hrdroom.hrdroombackend.service.AuthService;
import org.hrdroom.hrdroombackend.utils.MailUtils;
import org.hrdroom.hrdroombackend.utils.OtpCode;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.hrdroom.hrdroombackend.utils.UserResponseJwtConverter;
import org.jspecify.annotations.NonNull;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final RestClient restClient;
    private final KeycloakConfig keycloak;
    private final Keycloak adminClient;
    private final MailUtils mailUtils;
    private final RedisTemplate<String, String> redisTemplate;
    private final UserAuthenticated authenticatedUser;
    private final UserResponseJwtConverter userResponseJwtConverter;

    @Override
    public LoginResponse login(@NonNull LoginRequest loginRequest) {

        String url = keycloak.getAuthUrl()
                + "/realms/" + keycloak.getRealm() + "/protocol/openid-connect/token";

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", keycloak.getClientId());
        form.add("client_secret", keycloak.getClientSecret());
        form.add("username", loginRequest.email());
        form.add("password", loginRequest.password());
        form.add("scope", "openid profile email");
        
        RestClient.ResponseSpec response = restClient.post().uri(url)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form).retrieve();

        List<UserRepresentation> user = adminClient.realm(keycloak.getRealm())
                .users()
                .searchByEmail(loginRequest.email(), true);

        if(response.toBodilessEntity().getStatusCode().is4xxClientError()){
            throw new UnAuthorizedAccessException("Invalid email or password!");
        }

        if (!user.isEmpty()) {
            if (!user.getFirst().isEmailVerified()) {
                throw new BadRequestException("This account is not verified. please verify first before login.");
            }
        }

        return response.toEntity(LoginResponse.class).getBody();
    }

    @Override
    public UserResponse register(RegisterRequest request) {

        UserRepresentation user = AuthService.getUser(request);
        Integer generation = 14;
        String genUUID = "c869ad7c-1e19-49fb-b087-52b938d14d38";
        String genName = "ITE 14th Generation";

        Map<String, List<String>> attributes = new HashMap<>();

        attributes.put("generation", List.of(String.valueOf(generation)));
        attributes.put("activeAcademicYearId", List.of(genUUID));
        attributes.put("academicYearName", List.of(genName));
        attributes.put("dateOfBirth", List.of(request.getDateOfBirth().toString()));
        attributes.put("gender", List.of(request.getGender().toLowerCase()));
        user.setAttributes(attributes);

        try(Response response = adminClient.realm(keycloak.getRealm()).users().create(user)){

            if(response.getStatus() == HttpStatus.CONFLICT.value()) {
                throw new ConflictException("Username or email already exists");
            }

            if (response.getStatus() != HttpStatus.CREATED.value()) {
                String errorBody = response.readEntity(String.class);
                throw new BadRequestException(
                        "Failed to create user. Status: " + response.getStatus()
                                + ", Reason: " + response.getStatusInfo()
                                + ", Body: " + errorBody
                );
            }

            String location = response.getHeaderString("Location");
            String userId = location.substring(location.lastIndexOf("/") + 1);

            UserRepresentation newUser = adminClient.realm(keycloak.getRealm())
                    .users()
                    .get(userId)
                    .toRepresentation();

            RoleRepresentation role = adminClient.realm(keycloak.getRealm())
                    .roles().get(UserRole.STUDENT.name())
                    .toRepresentation();

            adminClient.realm(keycloak.getRealm())
                    .users()
                    .get(userId)
                    .roles()
                    .realmLevel()
                    .add(List.of(role));

            Optional<String> realmRole = adminClient.realm(keycloak.getRealm())
                    .users()
                    .get(userId)
                    .roles()
                    .realmLevel()
                    .listAll()
                    .stream()
                    .filter(roleRepresentation -> roleRepresentation.getName().equals(UserRole.STUDENT.name())
                            || roleRepresentation.getName().equals(UserRole.INSTRUCTOR.name()))
                    .map(RoleRepresentation::getName).toList().stream().findFirst();

            sendOtpVerificationCode(user.getEmail(), OTP_ACTION.REGISTRATION);

            return UserResponse.builder()
                    .userId(userId)
                    .username(newUser.getUsername())
                    .firstName(newUser.getFirstName())
                    .lastName(newUser.getLastName())
                    .username(newUser.getUsername())
                    .dateOfBirth(LocalDate.parse(newUser.getAttributes().get("dateOfBirth").getFirst()))
                    .gender(newUser.getAttributes().get("gender").getFirst())
                    .email(newUser.getEmail())
                    .emailVerified(newUser.isEmailVerified())
                    .role(realmRole.get())
                    .generation(generation)
                    .academicYearName(genName)
                    .activeAcademicYearId(genUUID)
                    .build();
        }
    }

    @Override
    public void logout(LogoutRequest logoutRequest) {

        String url = keycloak.getAuthUrl() + "/realms/" + keycloak.getRealm()
                + "/protocol/openid-connect/logout";

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", keycloak.getClientId());
        form.add("client_secret", keycloak.getClientSecret());
        form.add("refresh_token", logoutRequest.getRefreshToken());

        restClient.post().uri(url)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form).retrieve()
                    .onStatus(status -> status == HttpStatus.BAD_REQUEST,
                            (request, response) -> {
                                throw new RuntimeException("Invalid Refresh Token!");
                            })
                    .toBodilessEntity();
    }

    @Override
    public void sendOtpVerificationCode(String email, OTP_ACTION action){

        List<UserRepresentation> user = adminClient.realm(keycloak.getRealm())
                .users()
                .searchByEmail(email, true);

        if(user.isEmpty()){
            throw new ResourceNotFoundException("Invalid email! This email are not registered.");
        }

        if (action == OTP_ACTION.REGISTRATION && user.getFirst().isEmailVerified()) {
            throw new BadRequestException("This account is already verified. You can login now.");
        }

        if (action == OTP_ACTION.FORGOT_PASSWORD && !user.getFirst().isEmailVerified()) {
            throw new BadRequestException("Please verify your account before resetting your password.");
        }

        String code = OtpCode.generate();

        redisTemplate.opsForValue().set(switch (action){
            case REGISTRATION -> "otp:registration:" + email;
            case FORGOT_PASSWORD -> "otp:forgot-password:" + email;
        }, code, Duration.ofMinutes(5));

        String content = mailUtils.getOtpEmailContent(user.getFirst().getLastName() + " " + user.getFirst().getFirstName(), code, action);

        mailUtils.sendMail(user.getFirst().getEmail(), switch (action){
            case REGISTRATION -> "OTP verification code";
            case FORGOT_PASSWORD -> "Password reset OTP code";
        }, content);

    }

    @Override
    public void verifyOtpCode(String email, String verificationCode, OTP_ACTION action){

        List<UserRepresentation> user = adminClient.realm(keycloak.getRealm())
                .users()
                .searchByEmail(email, true);

        if(user.isEmpty()){
            throw new ResourceNotFoundException("Invalid email! This email are not registered.");
        }

        if(!verificationCode.equals(redisTemplate.opsForValue().get(switch (action){
            case REGISTRATION -> "otp:registration:" + email;
            case FORGOT_PASSWORD -> "otp:forgot-password:" + email;
        }))){
            throw new BadRequestException("Invalid verification code");
        }

        user.getFirst().setEmailVerified(true);
        adminClient.realm(keycloak.getRealm())
                .users()
                .get(user.getFirst().getId())
                .update(user.getFirst());

        redisTemplate.delete(switch (action){
            case REGISTRATION -> "otp:registration:" + email;
            case FORGOT_PASSWORD -> "otp:forgot-password:" + email;
        });
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        sendOtpVerificationCode(request.getEmail(), OTP_ACTION.FORGOT_PASSWORD);
    }

    @Override
    public void resetPassword(ResetPasswordRequest request, Boolean isResetPassword) {

        if (isResetPassword == null) {
            isResetPassword = true;
        }

        UserRepresentation user = adminClient.realm(keycloak.getRealm())
                .users()
                .searchByEmail(authenticatedUser.getCurrentUser().getEmail(), true)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Invalid email! This email are not registered."));

        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new RuntimeException("The password and confirm new password do not match.");
        }

        if (isResetPassword) {
            validateCurrentPassword(
                    authenticatedUser.getCurrentUser().getUsername(),
                    request.getCurrentPassword()
            );
        }

        CredentialRepresentation newCredential = new CredentialRepresentation();
        newCredential.setType(OAuth2Constants.PASSWORD);
        newCredential.setValue(request.getNewPassword());
        newCredential.setTemporary(false);

        adminClient.realm(keycloak.getRealm())
                .users()
                .get(user.getId())
                .resetPassword(newCredential);
    }

    @Override
    public UserResponse getProfile(Authentication authentication) {

        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new RuntimeException("Something went wrong. Please login again!");
        }

        String token = jwt.getTokenValue();

        ResponseEntity<Map<String, Object>> response = restClient.get()
                .uri(keycloak.getAuthUrl()
                        + "/realms/" + keycloak.getRealm()
                        + "/protocol/openid-connect/userinfo")
                .accept(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve().toEntity(new ParameterizedTypeReference<>() {});

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Cannot fetch user information");
        }


        UserResponse user = UserResponse.builder()
                .userId(response.getBody().get("sub").toString())
                .firstName(response.getBody().get("given_name").toString())
                .lastName(response.getBody().get("family_name").toString())
                .username(response.getBody().get("preferred_username").toString())
                .email(response.getBody().get("email").toString())
                .emailVerified(Boolean.TRUE.equals(response.getBody().get("email_verified")))
                .role(userResponseJwtConverter.extractUserRole(jwt))
                .dateOfBirth(LocalDate.parse(response.getBody().get("birthdate").toString()))
                .address(Optional.ofNullable(response.getBody().get("address")).map(Object::toString).orElse(null))
                .generation(Integer.parseInt(response.getBody().get("generation").toString()))
                .academicYearName(response.getBody().get("academic_year_name").toString())
                .activeAcademicYearId(response.getBody().get("active_academic_year_id").toString())
                .gender(response.getBody().get("gender").toString())
                .profileImageUrl(null)
                .build();

        return user;
    }
    @Override
    public LoginResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {

        String url = keycloak.getAuthUrl()
                + "/realms/" + keycloak.getRealm() + "/protocol/openid-connect/token";

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", OAuth2Constants.REFRESH_TOKEN);
        form.add("client_id", keycloak.getClientId());
        form.add("client_secret", keycloak.getClientSecret());
        form.add("refresh_token", refreshTokenRequest.getRefreshToken());

        RestClient.ResponseSpec response = restClient.post().uri(url)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form).retrieve();

        if(response.toBodilessEntity().getStatusCode().is4xxClientError()){
            throw new RuntimeException("Invalid refresh token");
        }


        return response.toEntity(LoginResponse.class).getBody();
    }

    private void validateCurrentPassword(String username, String currentPassword) {
        try {
            Keycloak userKeycloak = KeycloakBuilder.builder()
                    .serverUrl(keycloak.getAuthUrl())
                    .realm(keycloak.getRealm())
                    .clientId(keycloak.getClientId())
                    .clientSecret(keycloak.getClientSecret())
                    .grantType(OAuth2Constants.PASSWORD)
                    .username(username)
                    .password(currentPassword)
                    .build();

            userKeycloak.tokenManager().getAccessToken();

        } catch (Exception e) {
            throw new RuntimeException("The old password is invalid.");
        }
    }
}


