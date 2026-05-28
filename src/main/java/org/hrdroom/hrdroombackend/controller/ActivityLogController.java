package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.UserActivityLogActionType;
import org.hrdroom.hrdroombackend.model.request.ActivityLogCreateRequest;
import org.hrdroom.hrdroombackend.model.response.ActivityLogResponse;
import org.hrdroom.hrdroombackend.model.response.ActivityLogSummaryResponse;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.service.ActivityLogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/activity-logs")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@Validated
@Tag(name = "Activity Log", description = "Endpoints for retrieving user activity logs")
public class ActivityLogController {

    private final ActivityLogService activityLogService;

    @GetMapping("/my")
    @Operation(summary = "Get the authenticated user's recent activity logs")
    public ApiResponse<List<ActivityLogResponse>> getMyActivityLogs(
            @RequestParam(required = false, defaultValue = "5") int limit
    ) {
        return ApiResponse.success(
                "Activity logs retrieved successfully",
                activityLogService.getMyActivityLogs(limit)
        );
    }

    @PostMapping
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Log a new activity for the authenticated user")
    public ApiResponse<ActivityLogResponse> createActivityLog(
            @Valid @RequestBody ActivityLogCreateRequest request
    ) {
        return ApiResponse.success(
                "Activity log created successfully",
                activityLogService.createMyActivityLog(request),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/users/{userId}")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get another user's recent activity logs (teacher only)")
    public ApiResponse<List<ActivityLogResponse>> getUserActivityLogs(
            @PathVariable UUID userId,
            @RequestParam(required = false, defaultValue = "5") int limit
    ) {
        return ApiResponse.success(
                "Activity logs retrieved successfully",
                activityLogService.getActivityLogs(userId, limit)
        );
    }

    @GetMapping
    @Operation(summary = "Filter the authenticated user's activity logs by type and date range")
    public ApiResponse<List<ActivityLogResponse>> filterActivityLogs(
            @RequestParam(required = false) UserActivityLogActionType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @Positive @RequestParam(defaultValue = "1") int page,
            @Positive @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.success(
                "Activity logs retrieved successfully",
                activityLogService.filterActivityLogs(type, from, to, page, size)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Fetch a single activity log (own logs only)")
    public ApiResponse<ActivityLogResponse> getActivityLogById(@PathVariable UUID id) {
        return ApiResponse.success(
                "Activity log retrieved successfully",
                activityLogService.getActivityLogById(id)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Delete an activity log (admin/teacher only)")
    public ApiResponse<Void> deleteActivityLog(@PathVariable UUID id) {
        activityLogService.deleteActivityLog(id);
        return ApiResponse.success("Activity log deleted");
    }

    @GetMapping("/summary")
    @Operation(summary = "Counts grouped by activity type within a time range (e.g. 7d, 24h, 2w)")
    public ApiResponse<ActivityLogSummaryResponse> summary(
            @RequestParam(required = false, defaultValue = "7d") String range
    ) {
        return ApiResponse.success(
                "Activity log summary",
                activityLogService.summary(range)
        );
    }
}
