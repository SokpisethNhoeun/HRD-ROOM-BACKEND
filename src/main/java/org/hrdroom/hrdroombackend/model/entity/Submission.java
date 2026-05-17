package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.SubmissionStatus;
import org.hrdroom.hrdroombackend.model.response.UserResponse;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission {
    private UUID submissionId;
    private SubmissionStatus status;
    private Boolean isResubmission;
    private Instant submittedAt;
    private Boolean isDeleted;
    private String studentNotes;
    private Instant updatedAt;
    private User user;
    private Assessment assessment;
}
