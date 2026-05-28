package org.hrdroom.hrdroombackend.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.config.AppConfig;
import org.hrdroom.hrdroombackend.model.request.GradeRequest;
import org.hrdroom.hrdroombackend.model.request.SubmissionRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.SubmissionResponse;
import org.hrdroom.hrdroombackend.service.SubmissionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/" + AppConfig.API_VERSION + "/submissions")
@RequiredArgsConstructor
@Tag(name = "Submission Management API")
@SecurityRequirement(name = "bearerAuth")
@Validated
public class SubmissionController {

    private final SubmissionService submissionService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @Operation(summary = "Submit a new submission")
    @PreAuthorize("hasAnyAuthority('student')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<SubmissionResponse>> createNewSubmission(
            @Parameter(schema = @Schema(implementation = SubmissionRequest.class))
            @RequestPart("submissionRequest") String submissionRequestJson,
            @RequestPart(value = "file", required = false) MultipartFile file
            ) throws JsonProcessingException {

        SubmissionRequest submissionRequest = objectMapper.readValue(submissionRequestJson, SubmissionRequest.class);

        Set<ConstraintViolation<SubmissionRequest>> violations = validator.validate(submissionRequest);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        ApiResponse<SubmissionResponse> response = ApiResponse.success("Submission created successfully",
                                                            submissionService.createSubmission(submissionRequest, file),
                                                            HttpStatus.CREATED);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Fetch specific submis" +
            "sion")
    @GetMapping("/{submissionId}")
    public ResponseEntity<ApiResponse<SubmissionResponse>> getSubmission(@PathVariable UUID submissionId){
        SubmissionResponse submissionResponse = submissionService.getSubmissionById(submissionId);
       return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("Submission fetch successfully",submissionResponse));
    }

    @Operation(summary = "Grade a submission")
    @PreAuthorize("hasAuthority('teacher')")
    @PostMapping("/grade")
    public ResponseEntity<ApiResponse<Void>> gradeSubmission(@Valid @RequestBody GradeRequest gradeRequest) {
        submissionService.gradeSubmission(gradeRequest);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("Submission graded successfully", null));
    }

    @Operation(summary = "Get all submissions")
    @PreAuthorize("hasAuthority('teacher')")
    @GetMapping
    public ResponseEntity<ApiResponse<List<SubmissionResponse>>> getAllSubmissions(
            @RequestParam(defaultValue = "1") @Positive Integer page,
            @RequestParam(defaultValue = "10") @Positive Integer size) {
        List<SubmissionResponse> responses = submissionService.getAllSubmissions(page, size);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("Submissions retrieved successfully", responses));
    }

    @Operation(summary = "Delete a submission")
    @PreAuthorize("hasAuthority('student')")
    @DeleteMapping("/{submissionId}")
    public ResponseEntity<ApiResponse<Void>> deleteSubmission(@PathVariable UUID submissionId) {
        submissionService.deleteSubmission(submissionId);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("Submission deleted successfully", null));
    }
}
