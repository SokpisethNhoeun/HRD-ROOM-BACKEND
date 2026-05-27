package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.AssessmentResource;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssessmentResponse {
    private UUID assessmentId;
    private String title;
    private String status;
    private String description;
    private String gradingRubric;
    private String assessmentType;
    private Instant dueAt;
    private Instant startAt;
    private Integer requiredDailyMinutes;
    private Integer maxScore;
    private AssignedByResponse assignedBy;
    private SubjectResponse subject;
    private List<SubmissionResponse> studentWorks;
    private List<AssessmentResource> resources;
    private Long totalTimeSpentMinutes;
    private Long timeSpentTodayMinutes;
    private Long remainingDailyMinutes;
    private List<WorkSessionResponse> workSessions;
    private String currentSubmissionStatus;
    private UUID meetingId;
}