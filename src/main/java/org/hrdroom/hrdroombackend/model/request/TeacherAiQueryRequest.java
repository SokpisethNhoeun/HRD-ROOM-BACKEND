package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TeacherAiQueryRequest(
        @NotBlank(message = "question is required")
        @Size(max = 500, message = "question must be 500 characters or fewer")
        String question
) {
}
