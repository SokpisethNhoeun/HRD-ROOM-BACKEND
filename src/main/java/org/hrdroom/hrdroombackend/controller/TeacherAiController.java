package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.request.TeacherAiQueryRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherAiQueryResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherAiStreamEvent;
import org.hrdroom.hrdroombackend.service.TeacherAiService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/ai/teacher")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@ConditionalOnExpression("'${gemini.api-key:}' != ''")
@Tag(name = "Teacher AI", description = "Natural-language analytics for teachers"
        + " (router-first, Gemini text-to-SQL fallback)")
public class TeacherAiController {

    private final TeacherAiService teacherAiService;

    @PostMapping("/ask")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Ask a natural-language question over all classroom data")
    public ApiResponse<TeacherAiQueryResponse> ask(@Valid @RequestBody TeacherAiQueryRequest request) {
        return ApiResponse.success(
                "AI answer generated",
                teacherAiService.ask(request.question())
        );
    }

    @PostMapping(value = "/ask/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Streaming variant: progressive SSE events as the pipeline runs")
    public Flux<ServerSentEvent<TeacherAiStreamEvent>> askStream(
            @Valid @RequestBody TeacherAiQueryRequest request) {
        return teacherAiService.askStreaming(request.question())
                .map(event -> ServerSentEvent.<TeacherAiStreamEvent>builder()
                        .event(event.type())
                        .data(event)
                        .build());
    }
}
