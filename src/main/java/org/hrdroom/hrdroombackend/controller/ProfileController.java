package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.config.AppConfig;
import org.hrdroom.hrdroombackend.model.entity.FileMetaData;
import org.hrdroom.hrdroombackend.model.enumeration.response.SuccessCode;
import org.hrdroom.hrdroombackend.model.request.UserProfileUpdateRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.service.UserProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/" + AppConfig.API_VERSION + "/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "User Profile", description = "Operations related to users")
public class ProfileController {

    private final UserProfileService userProfileService;

    @Operation(summary = "Get current user profile", description = "Fetches the profile information of the currently authenticated user using the provided bearer token.")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .message("Fetch user information successfully")
                .payload(userProfileService.getCurrentUserProfile())
                .status(HttpStatus.OK.value())
                .isSuccess(true)
                .code(SuccessCode.USER_RETRIEVED.name())
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build());
    }

    @Operation(
            summary = "fetch user profile",
            description = "fetch user profile by their user id")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> getProfileById(@PathVariable UUID userId, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .message("Fetch user profile successfully")
                .payload(userProfileService.getUserById(userId))
                .status(HttpStatus.OK.value())
                .code(SuccessCode.USERS_RETRIEVED.name())
                .isSuccess(true)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build());
    }

    @Operation(
            summary = "Update current user profile",
            description = "user update their own profile information")
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<Void>> updateProfile(HttpServletRequest request, @Valid @RequestBody UserProfileUpdateRequest user) {

        userProfileService.updateUserProfile(user);

        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("User profile updated successfully")
                .status(HttpStatus.OK.value())
                .code(SuccessCode.USER_UPDATED.name())
                .isSuccess(true)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build());
    }

    @Operation(summary = "Upload profile user")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<FileMetaData>> uploadProfileImage(@RequestParam MultipartFile file, HttpServletRequest request) {
        FileMetaData fileMetaData = userProfileService.uploadProfileImage(file);
        return ResponseEntity.ok(ApiResponse.<FileMetaData>builder()
                .message("Profile image uploaded successfully")
                .payload(fileMetaData)
                .status(HttpStatus.CREATED.value())
                .code(SuccessCode.SUCCESS.name())
                .isSuccess(true)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build());
    }
}
