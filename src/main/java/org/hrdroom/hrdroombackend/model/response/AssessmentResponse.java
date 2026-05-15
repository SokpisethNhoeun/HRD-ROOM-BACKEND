package org.hrdroom.hrdroombackend.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentResponse {
    private UUID taskId;
    private String title;
    private String status;
    private String taskType;
    private Instant dueAt;
    private String subjectName; // From JOIN
    private String creatorName; // From JOIN (User)
}