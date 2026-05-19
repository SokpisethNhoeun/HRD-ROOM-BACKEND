package org.hrdroom.hrdroombackend.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentType;

import java.time.Instant;
import java.util.List;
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
    private AssessmentType assessmentType;
    private Instant startAt;
    private Instant dueAt;
    private Integer requiredDailyMinutes;
    private Boolean allowLateSubmissions;
    private String createdTimeZone;
    private UUID subjectId;
    private List<String> resourceLink;
}
