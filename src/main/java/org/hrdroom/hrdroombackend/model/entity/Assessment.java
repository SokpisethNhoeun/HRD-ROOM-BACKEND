package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentStatus;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentType;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Assessment {
    private UUID assessmentId;
    private String title;
    private String gradingRubric;
    private String description;
    private Integer maxScore;
    private AssessmentType assessmentType;
    private AssessmentStatus status;
    private Instant startAt;
    private Instant dueAt;
    private Integer requiredDailyMinutes;
    private Boolean allowLateSubmissions;
    private String createdTimeZone;
    private Boolean isDeleted;
    private Instant createdAt;
    private Instant updatedAt;
    private UUID userId;
    private UUID subjectId;
}
