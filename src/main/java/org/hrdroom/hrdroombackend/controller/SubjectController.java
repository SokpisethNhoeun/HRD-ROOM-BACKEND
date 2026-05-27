package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.config.AppConfig;
import org.hrdroom.hrdroombackend.model.enumeration.subject.SubjectSortBy;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.SubjectResponse;
import org.hrdroom.hrdroombackend.service.SubjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/" + AppConfig.API_VERSION + "/subjects")
@Tag(name = "Subject Management")
@SecurityRequirement(name = "bearerAuth")
@Validated
public class SubjectController {

    private final SubjectService subjectService;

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
}
