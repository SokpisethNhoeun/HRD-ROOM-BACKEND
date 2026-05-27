package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentStatus;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentType;
import org.hrdroom.hrdroombackend.model.response.UserResponse;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assessment {
    private UUID assessmentId;
    private String title;
    private String gradingRubric;
    private String description;
    private Integer maxScore;
    private AssessmentType assessmentType; // ENUM
    private AssessmentStatus status;   // ENUM
    private Instant startAt;
    private Instant dueAt;
    private Integer requiredDailyMinutes;
    private Boolean isDeleted;
    private Boolean allowLateSubmissions;
    private String createdTimeZone;
    private Instant createdAt;
    private Instant updatedAt;
    private UUID userId;
    private UUID subjectId;
    private Subject subject;
}
