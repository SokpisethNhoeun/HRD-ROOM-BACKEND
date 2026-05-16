package org.hrdroom.hrdroombackend.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.config.AppConfig;
import org.hrdroom.hrdroombackend.model.entity.SubmissionResource;
import org.hrdroom.hrdroombackend.model.request.SubmissionRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.SubmissionResponse;
import org.hrdroom.hrdroombackend.service.SubmissionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/" + AppConfig.API_VERSION + "/submission")
@RequiredArgsConstructor
@Tag(name = "Submission Management API")
@SecurityRequirement(name = "bearerAuth")
public class SubmissionController {

    private final SubmissionService submissionService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @Operation(summary = "Submit a new submission")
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

    @Operation(summary = "Fetch specific submission")
    @GetMapping("/{submissionId}")
    public ResponseEntity<ApiResponse<SubmissionResponse>> getSubmission(@PathVariable UUID submissionId){
        SubmissionResponse submissionResponse = submissionService.getSubmissionById(submissionId);
       return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("Submission fetch successfully",submissionResponse));
    }
}
