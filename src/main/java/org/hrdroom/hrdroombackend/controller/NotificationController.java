package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.config.AppConfig;
import org.hrdroom.hrdroombackend.model.enumeration.response.SuccessCode;
import org.hrdroom.hrdroombackend.model.request.NotificationRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.NotificationResponse;
import org.hrdroom.hrdroombackend.service.NotificationService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/" + AppConfig.API_VERSION + "/notifications")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Notifications", description = "Operations related to notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserAuthenticated userAuthenticated;

    @Operation(summary = "Get current user notifications")
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getMyNotifications(HttpServletRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        return ResponseEntity.ok(ApiResponse.<List<NotificationResponse>>builder()
                .message("Fetch notifications successfully")
                .payload(notificationService.getNotificationsByUserId(userId))
                .status(HttpStatus.OK.value())
                .isSuccess(true)
                .code(SuccessCode.SUCCESS.name())
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build());
    }

    @Operation(summary = "Get unread notifications count")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(HttpServletRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        return ResponseEntity.ok(ApiResponse.<Long>builder()
                .message("Fetch unread count successfully")
                .payload(notificationService.getUnreadCount(userId))
                .status(HttpStatus.OK.value())
                .isSuccess(true)
                .code(SuccessCode.SUCCESS.name())
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build());
    }

    @Operation(summary = "Mark a notification as read")
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable UUID notificationId, HttpServletRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        notificationService.markAsRead(userId, notificationId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("Notification marked as read")
                .status(HttpStatus.OK.value())
                .isSuccess(true)
                .code(SuccessCode.SUCCESS.name())
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build());
    }

    @Operation(summary = "Mark all notifications as read")
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(HttpServletRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("All notifications marked as read")
                .status(HttpStatus.OK.value())
                .isSuccess(true)
                .code(SuccessCode.SUCCESS.name())
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build());
    }

    @Operation(summary = "Delete a notification")
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(@PathVariable UUID notificationId, HttpServletRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        notificationService.deleteNotification(userId, notificationId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .message("Notification deleted")
                .status(HttpStatus.OK.value())
                .isSuccess(true)
                .code(SuccessCode.SUCCESS.name())
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build());
    }

    @Operation(summary = "Create a notification")
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createNotification(@Valid @RequestBody NotificationRequest notificationRequest, HttpServletRequest request) {
        notificationService.createNotification(notificationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<Void>builder()
                .message("Notification created successfully")
                .status(HttpStatus.CREATED.value())
                .isSuccess(true)
                .code(SuccessCode.SUCCESS.name())
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build());
    }
}
