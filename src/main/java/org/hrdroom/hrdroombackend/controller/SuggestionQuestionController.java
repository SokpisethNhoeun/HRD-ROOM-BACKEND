package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.service.TeacherAiService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai/teacher/suggested-questions")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@ConditionalOnExpression("'${gemini.api-key:}' != ''")
@Tag(name = "Suggestion Questions",
        description = "Predefined suggested questions a teacher can ask the assistant")
public class SuggestionQuestionController {

    private final TeacherAiService teacherAiService;

    @GetMapping
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get the 3 predefined suggested questions (fixed, not AI-generated)")
    public ApiResponse<List<String>> getSuggestedQuestions() {
        return ApiResponse.success(
                "Suggested questions retrieved",
                teacherAiService.suggestedQuestions()
        );
    }
}
