package org.hrdroom.hrdroombackend.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentType;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentRequest {
    @NotNull(message = "title" + ValidationUtils.Messages.IS_REQUIRED)
    @NotBlank(message = "title cannot blank")
    @Size(min = 4, max = 255, message = "title should be start from 4 to 255 characters")
    private String title;

    @Size(max = 2500, message = "description at least have 2500 characters")
    private String description;

    @NotBlank
    @Pattern(
            regexp = ValidationUtils.Regex.GRADING_RUBRIC,
            message = "Format must be Key:Value; and repeat"
    )
    @Schema(example = "Algorithms:10;")
    private String gradingRubric;

    @NotNull(message = "maxScore" + ValidationUtils.Messages.IS_REQUIRED)
    @Min(10)
    @Max(100)
    private Integer maxScore;

    @NotNull(message = "assessmentType" +  ValidationUtils.Messages.IS_REQUIRED)
    private AssessmentType assessmentType;

    @NotNull(message = "startAt" + ValidationUtils.Messages.IS_REQUIRED)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Instant startAt;

    @NotNull(message = "dueAt" + ValidationUtils.Messages.IS_REQUIRED)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Instant dueAt;

    @Min(5)
    private Integer requiredDailyMinutes;

    private Boolean allowLateSubmissions;

    @NotBlank(message = "createdTimeZone cannot blank")
    @NotNull(message = "createdTimeZone" + ValidationUtils.Messages.IS_REQUIRED)
    private String createdTimeZone;

    @NotNull(message = "subjectId" + ValidationUtils.Messages.IS_REQUIRED)
    private UUID subjectId;

    private List<String> resourceLink;

    private List<UUID> classroomIds;
}
