package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.config.AppConfig;
import org.hrdroom.hrdroombackend.model.enumeration.response.SuccessCode;
import org.hrdroom.hrdroombackend.model.request.auth.*;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.enumeration.OTP_ACTION;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.LoginResponse;
import org.hrdroom.hrdroombackend.service.AuthService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/" + AppConfig.API_VERSION + "/auth" )
@RequiredArgsConstructor
@Validated
@Tag(name = "Authentication Controller")
public class AuthController {

    private final AuthService authService;
    private final UserAuthenticated userAuthenticated;

    @Operation(
            summary = "Login user",
            description = "Authenticates a user using their login credentials and returns access token, refresh token, and user login information."
    )
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {

        return ResponseEntity.ok(ApiResponse.<LoginResponse>builder()
                .message("Login success")
                .payload(authService.login(loginRequest))
                .status(HttpStatus.OK.value())
                .code(SuccessCode.LOGIN_SUCCESS.name())
                .isSuccess(true)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build());
    }

    @Operation(
            summary = "Register new user",
            description = "Creates a new user account using the provided registration information. After successful registration, the new user information is returned."
    )
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {

        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .message("User register successfully")
                .payload(authService.register(request))
                .status(HttpStatus.CREATED.value())
                .isSuccess(true)
                .code(SuccessCode.USER_REGISTERED.name())
                .timestamp(Instant.now())
                .build());
    }

    @Operation(
            summary = "Logout user",
            description = "Logs out the current user by invalidating or removing the provided refresh token/session information."
    )
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody LogoutRequest logoutRequest) {
        authService.logout(logoutRequest);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("User logout successfully")
                .payload(null)
                .status(HttpStatus.OK.value())
                .isSuccess(true)
                .code(SuccessCode.LOGOUT_SUCCESS.name())
                .timestamp(Instant.now())
                .build());
    }

    @Operation(
            summary = "Resend OTP code",
            description = "Sends a new OTP verification code to the provided email address based on the requested OTP action, such as registration verification or password reset."
    )
    @PostMapping("/otp/resend")
    public ResponseEntity<ApiResponse<Void>> resendOTPCode(@Valid @RequestBody OtpResendRequest request) {
        authService.sendOtpVerificationCode(request.getEmail(), OTP_ACTION.valueOf(request.getAction()));

        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("OTP code has been sent successfully. please check your mailbox.")
                .payload(null)
                .status(HttpStatus.OK.value())
                .isSuccess(true)
                .code(SuccessCode.SUCCESS.name())
                .timestamp(Instant.now())
                .build());
    }

    @Operation(summary = "Verify OTP code",
            description = "Verifies the OTP code sent to the user's email address for the selected OTP action."
    )
    @PostMapping("/otp/verify")
    public ResponseEntity<ApiResponse<?>> otpCodeVerification(@Valid @RequestBody OtpVerifyRequest request) {

        String forgotPasswordToken = authService.verifyOtpCode(request.getEmail(), request.getCode(),OTP_ACTION.valueOf(request.getAction()));

        if(forgotPasswordToken != null) {

            Map<String, String> payload = new HashMap<>();
            payload.put("token", forgotPasswordToken);

            return ResponseEntity.ok(ApiResponse.<Map<String, String>>builder()
                    .message("You are successfully verified.")
                    .payload(payload)
                    .status(HttpStatus.OK.value())
                    .isSuccess(true)
                    .code(SuccessCode.SUCCESS.name())
                    .timestamp(Instant.now())
                    .build());
        }

        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("You are successfully verified.")
                .payload(null)
                .status(HttpStatus.OK.value())
                .isSuccess(true)
                .code(SuccessCode.SUCCESS.name())
                .timestamp(Instant.now())
                .build());
    }

    @Operation(
            summary = "Request forgot password",
            description = "Starts the forgot password process by validating the user's email and sending an OTP or reset verification code."
    )
    @PostMapping("/password/forgot")
    public ResponseEntity<ApiResponse<String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok(ApiResponse.any("The forgot password has been processed successfully."));
    }

    @Operation(
            summary = "Change password",
            description = "Changes the authenticated user's password using the provided new password and confirmation password. This endpoint requires a bearer token."
    )
    @PreAuthorize("isAuthenticated()")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/password/change")
    public ResponseEntity<ApiResponse<String>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {

        authService.changePassword(request);

        return ResponseEntity.ok(ApiResponse.any("Password has been changed successfully."));
    }

    @Operation(
            summary = "Reset password",
            description = "Resets the user's password after successful verification, usually from the forgot password flow. This endpoint requires a bearer token."
    )
    @PostMapping("/password/reset")
    public ResponseEntity<ApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {

        authService.resetPassword(request);

        ApiResponse<String> response = ApiResponse.success("Reset password successfully");

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Refresh access token",
            description = "Generates a new access token using a valid refresh token."
    )
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {

       ApiResponse<LoginResponse> response = ApiResponse.any("Refresh token successfully", authService.refreshToken(refreshTokenRequest));
       return ResponseEntity.ok(response);
    }
}
