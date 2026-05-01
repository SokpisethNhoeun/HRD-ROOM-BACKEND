//package org.hrdroom.hrdroombackend.controller;
//
//import io.swagger.v3.oas.annotations.security.SecurityRequirement;
//import lombok.RequiredArgsConstructor;
//import org.hrdroom.hrdroombackend.model.response.UserResponse;
//import org.hrdroom.hrdroombackend.model.response.ApiResponse;
//import org.hrdroom.hrdroombackend.service.AuthService;
//import org.hrdroom.hrdroombackend.service.ProfileService;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.time.Instant;
//
//@RestController
//@RequestMapping("/api/v1/profile")
//@RequiredArgsConstructor
//@SecurityRequirement(name = "bearerAuth")
//public class ProfileController {
//
//    private final ProfileService profileService;
//    private final AuthService authService;
//
////    @GetMapping
////    public ResponseEntity<ApiResponse<UserResponse>> getProfile(Authentication authentication) {
////
////        ApiResponse<UserResponse> response = ApiResponse.<UserResponse>builder()
////                .message("Fetch user information successfully")
////                .payload(profileService.getProfile(authentication))
////                .status(HttpStatus.OK)
////                .isSuccess(true)
////                .timestamp(Instant.now())
////                .build();
////
////        return ResponseEntity.ok(response);
////    }
//
//}
