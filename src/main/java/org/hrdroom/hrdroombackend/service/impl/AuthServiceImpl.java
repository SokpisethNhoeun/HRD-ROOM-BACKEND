package org.hrdroom.hrdroombackend.service.impl;

import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.mapper.ClassroomMapper;
import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.repository.RoleRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.service.AcademicYearService;
import org.hrdroom.hrdroombackend.config.KeycloakConfig;
import org.hrdroom.hrdroombackend.exception.*;
import org.hrdroom.hrdroombackend.mapper.LoginResponseMapper;
import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.AcademicYear;
import org.hrdroom.hrdroombackend.model.request.auth.*;
import org.hrdroom.hrdroombackend.model.response.ActiveAcademicYearResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.enumeration.OTP_ACTION;
import org.hrdroom.hrdroombackend.model.enumeration.UserRole;
import org.hrdroom.hrdroombackend.model.response.LoginResponse;
import org.hrdroom.hrdroombackend.model.response.keycloak.KeycloakTokenResponse;
import org.hrdroom.hrdroombackend.model.response.keycloak.KeycloakUserInfoResponse;
import org.hrdroom.hrdroombackend.service.AuthService;
import org.hrdroom.hrdroombackend.service.ClassroomService;
import org.hrdroom.hrdroombackend.utils.*;
import org.jspecify.annotations.NonNull;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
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
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final RestClient restClient;
    private final KeycloakConfig keycloak;
    private final Keycloak adminClient;
    private final MailUtils mailUtils;
    private final RedisTemplate<String, String> redisTemplate;
    private final UserAuthenticated authenticatedUser;
    private final UserResponseJwtConverter userResponseJwtConverter;
    private final AcademicYearService academicYearService;
    private final LoginResponseMapper loginResponseMapper;
    private final UserMapper userMapper;
    private final ClassroomService classroomService;
    private final ClassroomMapper classroomMapper;
    private final JwtHelper jwtHelper;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    public LoginResponse login(@NonNull LoginRequest loginRequest) {

        List<UserRepresentation> user = adminClient.realm(keycloak.getRealm())
                .users()
                .searchByEmail(loginRequest.getEmail(), true);

        ResponseEntity<KeycloakTokenResponse> tokenResponse = loginHelper(loginRequest).toEntity(KeycloakTokenResponse.class);

        if (!user.isEmpty()) {
            if (!user.getFirst().isEmailVerified()) {
                throw new BadRequestException("This account is not verified. please verify first before login.");
            }
        }

        if(tokenResponse.getStatusCode().is4xxClientError()){
            throw new UnAuthorizedAccessException("Invalid email or password!");
        }

        return loginResponseMapper.toLoginResponse(tokenResponse.getBody());
    }

    @Override
    public UserResponse register(RegisterRequest request) {

        if (userRepository.findByEmail(request.getEmail()) != null) {
            throw new ConflictException("Email already exists");
        }

        UserRepresentation user = buildUserRepresentation(request);

        Classroom classroom = classroomService.getClassroomById(request.getClassroomId());

        if (classroom == null) {
            throw new ResourceNotFoundException("Classroom with id " + request.getClassroomId() + " not found.");
        }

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
                    .roles().get(UserRole.STUDENT.getValue().toLowerCase())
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
                    .filter(roleRepresentation -> roleRepresentation.getName().equals(UserRole.STUDENT.getValue().toLowerCase())
                            || roleRepresentation.getName().equals(UserRole.TEACHER.getValue().toLowerCase()))
                    .map(RoleRepresentation::getName).toList().stream().findFirst();

            AcademicYear activeYear = academicYearService.getActiveAcademicYear();
            ActiveAcademicYearResponse academicYear = ActiveAcademicYearResponse.builder()
                    .academicYearId(activeYear.getAcademicYearId())
                    .name(activeYear.getName())
                    .generation(activeYear.getGeneration())
                    .build();

            sendOtpVerificationCode(user.getEmail(), OTP_ACTION.REGISTRATION);

            UUID roleId = roleRepository.findRoleIdByName(UserRole.STUDENT.getValue().toLowerCase());

            User userEntity = User.builder()
                    .keycloakUserId(UUID.fromString(userId))
                    .username(newUser.getUsername())
                    .firstName(newUser.getFirstName())
                    .lastName(newUser.getLastName())
                    .email(newUser.getEmail())
                    .gender(newUser.getAttributes().get("gender") != null ? newUser.getAttributes().get("gender").getFirst() : request.getGender().toLowerCase())
                    .birthdate(request.getBirthdate())
                    .address(newUser.getAttributes().get("address") != null ? newUser.getAttributes().get("address").getFirst() : "")
                    .profileImage(newUser.getAttributes().get("profileImageUrl") != null ? newUser.getAttributes().get("profileImageUrl").getFirst() : "")
                    .isVerified(newUser.isEmailVerified())
                    .isDeleted(false)
                    .timeZone(TimeZone.getDefault().getDisplayName())
                    .createdAt(Instant.now())
                    .roleId(roleId)
                    .academicYearId(classroom.getAcademicYearId())
                    .classroomId(request.getClassroomId())
                    .build();

            userRepository.insertUser(userEntity);

            return UserResponse.builder()
                    .userId(UUID.fromString(userId))
                    .firstName(newUser.getFirstName())
                    .lastName(newUser.getLastName())
                    .username(newUser.getUsername())
                    .birthdate(newUser.getAttributes().get("birthdate") != null ? LocalDate.parse(newUser.getAttributes().get("birthdate").getFirst()) : request.getBirthdate())
                    .gender(newUser.getAttributes().get("gender") != null ? newUser.getAttributes().get("gender").getFirst() : request.getGender().toLowerCase())
                    .email(newUser.getEmail())
                    .isVerified(newUser.isEmailVerified())
                    .role(realmRole.orElse(null))
                    .activeAcademicYearId(academicYear)
                    .classroom(classroomMapper.toClassroomProfileResponse(classroom))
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
                                throw new BadRequestException("Invalid Refresh Token!");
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

        mailUtils.sendMail(user.getFirst().getEmail(), switch (action){
            case REGISTRATION -> "OTP verification code";
            case FORGOT_PASSWORD -> "Password reset OTP code";
        }, user.getFirst().getFirstName() + " " + user.getFirst().getLastName(), code);
    }

    @Override
    public String verifyOtpCode(String email, String verificationCode, OTP_ACTION action){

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

        if(action.equals(OTP_ACTION.FORGOT_PASSWORD)){
            String token = jwtHelper.generateToken(email);
            redisTemplate.opsForValue().set(token, token,Duration.ofMinutes(8));
            return token;
        }


        return null;
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        sendOtpVerificationCode(request.getEmail(), OTP_ACTION.FORGOT_PASSWORD);
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {

        if(!jwtHelper.validateToken(request.getToken()) && redisTemplate.hasKey(request.getToken())){
            throw new BadRequestException("Invalid token!");
        }

        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new BadRequestException("The password and confirm new password do not match.");
        }

        CredentialRepresentation newCredential = new CredentialRepresentation();
        newCredential.setType(OAuth2Constants.PASSWORD);
        newCredential.setValue(request.getNewPassword());
        newCredential.setTemporary(false);

        String email = jwtHelper.extractEmail(request.getToken());

        String userId = adminClient.realm(keycloak.getRealm())
                .users()
                .searchByEmail(email, true)
                .getFirst().getId();

        adminClient.realm(keycloak.getRealm())
                .users()
                .get(userId)
                .resetPassword(newCredential);

        redisTemplate.delete(request.getToken());
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        UserResponse currentUser = authenticatedUser.getCurrentUser();

        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new BadRequestException("The password and confirm new password do not match.");
        }

        // Validate old password
        validateCurrentPassword(currentUser.getEmail(), request.getOldPassword());

        UserRepresentation user = adminClient.realm(keycloak.getRealm())
                .users()
                .get(currentUser.getUserId().toString())
                .toRepresentation();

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
            throw new UnAuthorizedAccessException("Something went wrong. Please login again!");
        }

        String token = jwt.getTokenValue();

        ResponseEntity<KeycloakUserInfoResponse> response = restClient.get()
                .uri(keycloak.getAuthUrl()
                        + "/realms/" + keycloak.getRealm()
                        + "/protocol/openid-connect/userinfo")
                .accept(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve().toEntity(KeycloakUserInfoResponse.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new BadRequestException("Cannot fetch user information");
        }

        UserResponse user = userMapper.toUserResponse(response.getBody());
        user.setRole(userResponseJwtConverter.extractUserRole(jwt));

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

        ResponseEntity<KeycloakTokenResponse> responseEntity = restClient.post().uri(url)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form).retrieve()
                .toEntity(KeycloakTokenResponse.class);

        if(responseEntity.getStatusCode().is4xxClientError()){
            throw new BadRequestException("Invalid refresh token");
        }

        return loginResponseMapper.toLoginResponse(responseEntity.getBody());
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
            throw new BadRequestException("The old password is invalid.");
        }
    }

    private RestClient.ResponseSpec loginHelper(LoginRequest loginRequest) {
        String url = keycloak.getAuthUrl()
                + "/realms/" + keycloak.getRealm() + "/protocol/openid-connect/token";

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", keycloak.getClientId());
        form.add("client_secret", keycloak.getClientSecret());
        form.add("username", loginRequest.getEmail());
        form.add("password", loginRequest.getPassword());
        form.add("scope", "openid profile email");

        return restClient.post().uri(url)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form).retrieve();
    }

    public UserRepresentation buildUserRepresentation(RegisterRequest request) {

        UserRepresentation user = new UserRepresentation();
        user.setEmail(request.getEmail());
        user.setUsername(UsernameGeneratorUtil.generateUsername(request.getFirstName(), request.getLastName()));
        user.setEmailVerified(false);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEnabled(true);

        CredentialRepresentation userPassword = new CredentialRepresentation();
        userPassword.setType(CredentialRepresentation.PASSWORD);
        userPassword.setValue(request.getPassword());
        userPassword.setTemporary(false);

        user.setCredentials(List.of(userPassword));

        LocalDate birthDate = request.getBirthdate();

        BirthdateValidator.validate(birthDate, 18, 65);

        AcademicYear activeAcademicYear =
                academicYearService.getActiveAcademicYear();

        if(activeAcademicYear == null){
            log.error("In register : something went wrong when request active academic year!");
            throw new BadRequestException("Something went wrong with register!");
        }

        Map<String, List<String>> attributes = new HashMap<>();

        Long generation = activeAcademicYear.getGeneration();
        UUID genUUID = activeAcademicYear.getAcademicYearId();
        String genName = activeAcademicYear.getName();

        attributes.put("generation", List.of(String.valueOf(generation)));
        attributes.put("activeAcademicYearId", List.of(genUUID.toString()));
        attributes.put("academicYearName", List.of(genName));
        attributes.put("birthdate", List.of(request.getBirthdate().toString()));
        attributes.put("gender", List.of(request.getGender().toLowerCase()));
        attributes.put("classroomId", List.of(request.getClassroomId().toString()));

        user.setAttributes(attributes);

        return user;
    }
}


