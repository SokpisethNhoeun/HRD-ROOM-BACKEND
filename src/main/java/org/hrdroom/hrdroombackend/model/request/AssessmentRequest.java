package org.hrdroom.hrdroombackend.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentStatus;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentType;
import org.hrdroom.hrdroombackend.model.enumeration.TaskType;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentRequest {
    private String title;
    private String description;
    private String gradingRubric;
    private Integer maxScore;
    private AssessmentStatus status;
    private AssessmentType assessmentType;
    private Instant startAt;
    private Instant dueAt;
    private Integer requiredDailyMinutes;
    private Boolean allowLateSubmissions;
    private String createdTimeZone;
    private UUID subjectId;
}
