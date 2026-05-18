package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.assessment.AssessmentSortBy;
import org.hrdroom.hrdroombackend.model.request.AssessmentAssignRequest;
import org.hrdroom.hrdroombackend.model.request.AssessmentRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.AssessmentAssignResponse;
import org.hrdroom.hrdroombackend.model.response.AssessmentResponse;
import org.hrdroom.hrdroombackend.model.response.SubmissionResponse;
import org.hrdroom.hrdroombackend.service.AssessmentService;
import org.hrdroom.hrdroombackend.service.SubmissionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/assessments")
@RequiredArgsConstructor
@Tag(name = "Assessment Management", description = "Endpoints for managing assessments")
@SecurityRequirement(name = "bearerAuth")
public class AssessmentController {

    private final AssessmentService assessmentService;
    private final SubmissionService submissionService;

    @GetMapping
    @Operation(summary = "Get all assessment data")
    public ApiResponse<List<AssessmentResponse>> getAllAssessment(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size,
            @RequestParam(required = false) AssessmentSortBy sortBy
            ){

        List<AssessmentResponse> responses = assessmentService.getAllAssessments(page, size, sortBy);

        return ApiResponse.success("Assessments retrieved successfully", responses);

    }

    @PreAuthorize("hasAuthority('teacher')")
    @PostMapping
    @Operation(summary = "Create a new assessment")
    public ApiResponse<AssessmentResponse> createAssessment(@Valid @RequestBody AssessmentRequest request) {
        AssessmentResponse response = assessmentService.createAssessment(request);
        return ApiResponse.success("Assessment created successfully", response, HttpStatus.CREATED);
    }

    @GetMapping("/{assessmentId}")
    @Operation(summary = "Get assessment by ID")
    public ApiResponse<AssessmentResponse> getAssessmentById(@PathVariable("assessmentId") UUID id) {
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
    @PutMapping("/{assessmentId}")
    @Operation(summary = "Update an existing assessment")
    public ApiResponse<AssessmentResponse> updateAssessment(@PathVariable("assessmentId") UUID id, @Valid @RequestBody AssessmentRequest request) {
        AssessmentResponse response = assessmentService.updateAssessment(id, request);
        return ApiResponse.success("Assessment updated successfully", response);
    }

    @PreAuthorize("hasAuthority('teacher')")
    @DeleteMapping("/{assessmentId}")
    @Operation(summary = "Delete an assessment")
    public ApiResponse<Void> deleteAssessment(@PathVariable("assessmentId") UUID id) {
        assessmentService.deleteAssessment(id);
        return ApiResponse.success("Assessment deleted successfully", null);
    }

    @PreAuthorize("hasAuthority('teacher')")
    @PostMapping("/assign")
    @Operation(summary = "Assign an assessment to a classroom")
    public ApiResponse<AssessmentAssignResponse> assignAssessment(@Valid @RequestBody AssessmentAssignRequest request) {
        AssessmentAssignResponse response = assessmentService.assignAssessment(request);
        return ApiResponse.success("Assessment assigned successfully", response, HttpStatus.CREATED);
    }

    @PreAuthorize("hasAuthority('teacher')")
    @DeleteMapping("/assign/{assignId}")
    @Operation(summary = "Unassign an assessment")
    public ApiResponse<Void> unassignAssessment(@PathVariable UUID assignId) {
        assessmentService.unassignAssessment(assignId);
        return ApiResponse.success("Assessment unassigned successfully", null);
    }

    @GetMapping("/{assessmentId}/assignments")
    @Operation(summary = "Get assignments for a specific assessment")
    public ApiResponse<List<AssessmentAssignResponse>> getAssignmentsByAssessmentId(@PathVariable("assessmentId") UUID id) {
        List<AssessmentAssignResponse> response = assessmentService.getAssignmentsByAssessmentId(id);
        return ApiResponse.success("Assignments retrieved successfully", response);
    }

    @GetMapping("/classroom/{classroomId}/assignments")
    @Operation(summary = "Get assignments for a specific classroom")
    public ApiResponse<List<AssessmentAssignResponse>> getAssignmentsByClassroomId(@PathVariable UUID classroomId) {
        List<AssessmentAssignResponse> response = assessmentService.getAssignmentsByClassroomId(classroomId);
        return ApiResponse.success("Assignments retrieved successfully", response);
    }

    @Operation(summary = "Fetch specific submission by assessment's id")
    @GetMapping("/{assessmentId}/submissions")
    public ResponseEntity<ApiResponse<List<SubmissionResponse>>> getSubmissionByAssessmentId(@PathVariable UUID assessmentId){
        List<SubmissionResponse> submissionResponse = submissionService.getSubmissionByAssessmentId(assessmentId);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("Submission fetch successfully",submissionResponse));
    }

    @Operation(summary = "Fetch current user's submission by assessment's id")
    @GetMapping("/{assessmentId}/submissions/my")
    public ResponseEntity<ApiResponse<List<SubmissionResponse>>> getMySubmissionByAssessmentId(@PathVariable UUID assessmentId){
        List<SubmissionResponse> submissionResponse = submissionService.getMySubmissionByAssessmentId(assessmentId);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("Submission fetch successfully",submissionResponse));
    }
}
