package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.request.WorkSessionRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.WorkSessionResponse;
import org.hrdroom.hrdroombackend.service.WorkSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/work-sessions")
@RequiredArgsConstructor
@Tag(name = "Work Session Management", description = "Endpoints for tracking time spent on assessments")
@SecurityRequirement(name = "bearerAuth")
public class WorkSessionController {

    private final WorkSessionService workSessionService;

//    @PostMapping
//    @Operation(summary = "Log a new work session")
//    public ApiResponse<WorkSessionResponse> logWorkSession(@Valid @RequestBody WorkSessionRequest request) {
//        WorkSessionResponse response = workSessionService.logWorkSession(request);
//        return ApiResponse.success("Work session logged successfully", response, HttpStatus.CREATED);
//    }

    @PostMapping("/start")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Log a new work session")
    public ApiResponse<WorkSessionResponse> startLogWorkSession(@Valid @RequestBody WorkSessionRequest workSessionRequest) {
        WorkSessionResponse response = workSessionService.startLogWorkSession(workSessionRequest);
        return ApiResponse.success("Work session logged successfully", response, HttpStatus.CREATED);
    }

    @PostMapping("/end")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Log a new work session")
    public ApiResponse<WorkSessionResponse> endLogWorkSession(@Valid @RequestBody WorkSessionRequest workSessionRequest) {
        WorkSessionResponse response = workSessionService.endLogWorkSession(workSessionRequest);
        return ApiResponse.success("End Work session logged successfully", response, HttpStatus.OK);
    }

    @GetMapping("/my")
    @Operation(summary = "Get current user's work sessions")
    public ApiResponse<List<WorkSessionResponse>> getMyWorkSessions(@RequestParam(required = false) UUID assessmentId) {
        List<WorkSessionResponse> response = workSessionService.getMyWorkSessions(assessmentId);
        return ApiResponse.success("Work sessions retrieved successfully", response);
    }

    @PreAuthorize("hasAuthority('teacher')")
    @GetMapping("/assessment/{assessmentId}")
    @Operation(summary = "Get all work sessions for a specific assessment (Teacher only)")
    public ApiResponse<List<WorkSessionResponse>> getWorkSessionsByAssessment(@PathVariable UUID assessmentId) {
        List<WorkSessionResponse> response = workSessionService.getWorkSessionsByAssessment(assessmentId);
        return ApiResponse.success("Work sessions retrieved successfully", response);
    }

    @DeleteMapping("/{workSessionId}")
    @Operation(summary = "Delete a work session")
    public ApiResponse<Void> deleteWorkSession(@PathVariable UUID workSessionId) {
        workSessionService.deleteWorkSession(workSessionId);
        return ApiResponse.success("Work session deleted successfully", null);
    }
}
