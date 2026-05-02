package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.request.auth.*;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.enumeration.OTP_ACTION;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.LoginResponse;
import org.hrdroom.hrdroombackend.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {

        return ResponseEntity.ok(ApiResponse.<LoginResponse>builder()
                .message("Login success")
                .payload(authService.login(loginRequest))
                .status(HttpStatus.OK)
                .isSuccess(true)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build());
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {

        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .message("User register successfully")
                .payload(authService.register(request))
                .status(HttpStatus.CREATED)
                .isSuccess(true)
                .timestamp(Instant.now())
                .build());
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(@Valid @RequestBody LogoutRequest logoutRequest) {
        authService.logout(logoutRequest);
        return ResponseEntity.ok(ApiResponse.any("logout successfully."));
    }

    @PostMapping("/otp/resend")
    public ResponseEntity<ApiResponse<String>> resendOTPCode(@RequestParam @Email(message = "email format is invalid") String email,
                                                             @RequestParam OTP_ACTION action) {
        authService.sendOtpVerificationCode(email, action);
        return ResponseEntity.ok(ApiResponse.any("OTP code has been sent successfully. please check your mailbox."));
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<ApiResponse<String>> otpCodeVerification(@RequestParam @Email(message = "email format is invalid") String email,
                                                                   @RequestParam @NotBlank(message = "otpCode is required") String otpCode,
                                                                   @RequestParam OTP_ACTION action) {

        authService.verifyOtpCode(email, otpCode, action);
        ApiResponse<String> response = ApiResponse.success("You are successfully verified.");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/password/forgot")
    public ResponseEntity<ApiResponse<String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok(ApiResponse.any("The forgot password has been processed successfully."));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/password/change")
    public ResponseEntity<ApiResponse<String>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {

        authService.resetPassword(ResetPasswordRequest.builder()
                .newPassword(request.getNewPassword())
                .currentPassword(null)
                .confirmNewPassword(request.getConfirmNewPassword())
                .build(), false);

        return ResponseEntity.ok(ApiResponse.any("Password has been changed successfully."));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/password/reset")
    public ResponseEntity<ApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {

        authService.resetPassword(request, true);

        ApiResponse<String> response = ApiResponse.success("Reset password successfully");

        return ResponseEntity.ok(response);
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(Authentication authentication) {

        ApiResponse<UserResponse> response = ApiResponse.<UserResponse>builder()
                .message("Fetch user information successfully")
                .payload(authService.getProfile(authentication))
                .status(HttpStatus.OK)
                .isSuccess(true)
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {

       ApiResponse<LoginResponse> response = ApiResponse.any("Refresh token successfully", authService.refreshToken(refreshTokenRequest));
       return ResponseEntity.ok(response);
    }
}
