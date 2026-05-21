package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.request.ActivityLogCreateRequest;
import org.hrdroom.hrdroombackend.model.response.ActivityLogResponse;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.service.ActivityLogService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/activity-logs")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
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
}
