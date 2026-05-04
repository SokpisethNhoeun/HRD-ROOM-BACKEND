package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.request.auth.*;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.enumeration.OTP_ACTION;
import org.hrdroom.hrdroombackend.model.response.LoginResponse;
import org.hrdroom.hrdroombackend.utils.BirthdateValidator;
import org.hrdroom.hrdroombackend.utils.UsernameGeneratorUtil;
import org.jspecify.annotations.NonNull;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface AuthService {

    LoginResponse login(LoginRequest loginRequest);
    UserResponse register(RegisterRequest request);
    void logout(LogoutRequest logoutRequest);

    void sendOtpVerificationCode(String email, OTP_ACTION action);

    void verifyOtpCode(String email, String verificationCode, OTP_ACTION action);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request, Boolean isResetPassword);

    static @NonNull UserRepresentation getUser(RegisterRequest request) {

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

        LocalDate birthDate = LocalDate.parse(request.getDateOfBirth().toString());

        BirthdateValidator.validate(birthDate, 18, 65);

        Map<String, List<String>> attributes = new HashMap<>();
        attributes.put("dateOfBirth", List.of(birthDate.toString()));

        attributes.put("gender", List.of(request.getGender().toLowerCase()));

        user.setAttributes(attributes);

        return user;
    }

    UserResponse getProfile(Authentication authentication);

    LoginResponse refreshToken(RefreshTokenRequest refreshTokenRequest);
}
