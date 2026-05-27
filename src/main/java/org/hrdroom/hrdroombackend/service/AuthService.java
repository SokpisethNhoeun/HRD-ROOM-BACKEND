package org.hrdroom.hrdroombackend.service;

import jakarta.validation.Valid;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.model.request.ValidationCurrentPasswordRequest;
import org.hrdroom.hrdroombackend.model.request.auth.*;
import org.hrdroom.hrdroombackend.model.response.ActiveAcademicYearResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.enumeration.OTP_ACTION;
import org.hrdroom.hrdroombackend.model.response.LoginResponse;
import org.hrdroom.hrdroombackend.model.response.keycloak.KeycloakTokenResponse;
import org.hrdroom.hrdroombackend.utils.BirthdateValidator;
import org.hrdroom.hrdroombackend.utils.UsernameGeneratorUtil;
import org.jspecify.annotations.NonNull;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface AuthService {

    LoginResponse login(LoginRequest loginRequest);
    UserResponse register(RegisterRequest request);
    void logout(LogoutRequest logoutRequest);

    void sendOtpVerificationCode(String email);

    String verifyOtpCode(String email, String verificationCode, OTP_ACTION action);

    void resetPassword(ResetPasswordRequest request);

    UserResponse getProfile(Authentication authentication);

    LoginResponse refreshToken(RefreshTokenRequest refreshTokenRequest);

    Map<String, String> ValidCurrentPassword(ValidationCurrentPasswordRequest request);
}
