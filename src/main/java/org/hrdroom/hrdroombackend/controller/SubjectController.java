package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.config.AppConfig;
import org.hrdroom.hrdroombackend.model.enumeration.subject.SubjectSortBy;
import org.hrdroom.hrdroombackend.model.request.SubjectAssignRequest;
import org.hrdroom.hrdroombackend.model.request.SubjectRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.SubjectResponse;
import org.hrdroom.hrdroombackend.service.SubjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/" + AppConfig.API_VERSION + "/subjects")
@Tag(name = "Subject Management")
@SecurityRequirement(name = "bearerAuth")
@Validated
public class SubjectController {

    private final SubjectService subjectService;
    private final UserAuthenticated userAuthenticated;

    @Operation(summary = "Get all subjects")
    @GetMapping
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> getAllSubjects(
            @RequestParam(defaultValue = "1") @Positive Integer page, @RequestParam(defaultValue = "10") @Positive Integer size,
            @RequestParam(required = false) SubjectSortBy sortBy
    ){
        List<SubjectResponse> subjects = subjectService.getAllSubjects(page, size, sortBy);
        ApiResponse<List<SubjectResponse>> response = ApiResponse.success("Fetch subjects successfully", subjects);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAuthority('admin')")
    @Operation(summary = "Create a new subject")
    @PostMapping
    public ResponseEntity<ApiResponse<SubjectResponse>> createSubject(@Valid @RequestBody SubjectRequest subjectRequest) {

        SubjectResponse response = subjectService.createSubject(subjectRequest);

        return ResponseEntity.ok(ApiResponse.success("Subject was created successfully", response, HttpStatus.CREATED));
    }

    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get subjects taught by current teacher")
    @GetMapping("/teacher")
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> getTaughtSubjects(){
        List<SubjectResponse> subjects = subjectService.getSubjectsByTeacherId(userAuthenticated.getCurrentUser().getUserId());
        ApiResponse<List<SubjectResponse>> response = ApiResponse.success("Fetch taught subjects successfully", subjects);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get subject by id")
    @GetMapping("/{subjectId}")
    public ResponseEntity<ApiResponse<SubjectResponse>> getSubjectById(@PathVariable UUID subjectId){
        SubjectResponse subject = subjectService.getSubjectById(subjectId);
        ApiResponse<SubjectResponse> response = ApiResponse.success("Fetch subject successfully", subject);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAuthority('admin')")
    @Operation(summary = "Update subject")
    @PutMapping("/{subjectId}")
    public ResponseEntity<ApiResponse<SubjectResponse>> updateSubject(@PathVariable UUID subjectId, @Valid @RequestBody SubjectRequest subjectRequest){
        SubjectResponse subject = subjectService.updateSubject(subjectId, subjectRequest);
        ApiResponse<SubjectResponse> response = ApiResponse.success("Subject updated successfully", subject);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAuthority('admin')")
    @Operation(summary = "Delete subject")
    @DeleteMapping("/{subjectId}")
    public ResponseEntity<ApiResponse<Void>> deleteSubject(@PathVariable UUID subjectId){
        subjectService.deleteSubject(subjectId);
        ApiResponse<Void> response = ApiResponse.success("Subject deleted successfully", null);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAuthority('admin')")
    @Operation(summary = "Assign subjects to a teacher")
    @PostMapping("/teacher/{teacherId}/assign")
    public ResponseEntity<ApiResponse<Void>> assignSubjects(
            @PathVariable UUID teacherId, @Valid @RequestBody SubjectAssignRequest subjectIds
    ){
        subjectService.assignSubjectsToTeacher(teacherId, subjectIds.getSubjectIds());
        return ResponseEntity.ok(ApiResponse.success("Subjects assigned to teacher successfully", null));
    }

    @PreAuthorize("hasAuthority('admin')")
    @Operation(summary = "Unassign a subject from a teacher")
    @DeleteMapping("/teacher/{teacherId}/unassign/{subjectId}")
    public ResponseEntity<ApiResponse<Void>> unassignSubject(
            @PathVariable UUID teacherId, @PathVariable UUID subjectId
    ){
        subjectService.unassignSubjectFromTeacher(teacherId, subjectId);
        return ResponseEntity.ok(ApiResponse.success("Subject unassigned from teacher successfully", null));
    }
}
