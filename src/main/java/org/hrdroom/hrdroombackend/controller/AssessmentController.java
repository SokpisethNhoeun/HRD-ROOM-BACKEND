package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.request.AssessmentRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.AssessmentResponse;
import org.hrdroom.hrdroombackend.service.AssessmentService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/assessments")
@RequiredArgsConstructor
@Tag(name = "Assessment Management", description = "Endpoints for managing assessments")
public class AssessmentController {

    private final AssessmentService assessmentService;

    @PreAuthorize("hasAuthority('teacher')")
    @PostMapping
    @Operation(summary = "Create a new assessment")
    public ApiResponse<AssessmentResponse> createAssessment(@Valid @RequestBody AssessmentRequest request) {
        AssessmentResponse response = assessmentService.createAssessment(request);
        return ApiResponse.success("Assessment created successfully", response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get assessment by ID")
    public ApiResponse<AssessmentResponse> getAssessmentById(@PathVariable UUID id) {
        AssessmentResponse response = assessmentService.getAssessmentById(id);
        return ApiResponse.success("Assessment retrieved successfully", response);
    }

    @GetMapping("/my")
    @Operation(summary = "Get current user's assessments")
    public ApiResponse<List<AssessmentResponse>> getMyAssessments() {
        List<AssessmentResponse> response = assessmentService.getMyAssessments();
        return ApiResponse.success("Assessments retrieved successfully", response);
    }

    @PreAuthorize("hasAuthority('teacher')")
    @PutMapping("/{id}")
    @Operation(summary = "Update an existing assessment")
    public ApiResponse<AssessmentResponse> updateAssessment(@PathVariable UUID id, @Valid @RequestBody AssessmentRequest request) {
        AssessmentResponse response = assessmentService.updateAssessment(id, request);
        return ApiResponse.success("Assessment updated successfully", response);
    }

    @PreAuthorize("hasAuthority('teacher')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an assessment")
    public ApiResponse<Void> deleteAssessment(@PathVariable UUID id) {
        assessmentService.deleteAssessment(id);
        return ApiResponse.success("Assessment deleted successfully", null);
    }
}
