package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentStatus;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentType;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentRequest {
    @NotBlank(message = "Title is required")
    private String title;
    private String gradingRubric;
    private String description;
    private Integer maxScore;

    @NotNull(message = "Assessment type is required")
    private AssessmentType assessmentType;

    @NotNull(message = "Status is required")
    private AssessmentStatus status;

    @NotNull(message = "Start time is required")
    private Instant startAt;

    @NotNull(message = "Due time is required")
    private Instant dueAt;
    private Integer requiredDailyMinutes;
    private Boolean allowLateSubmissions;
    private String createdTimeZone;

    @NotNull(message = "Subject ID is required")
    private UUID subjectId;
}
