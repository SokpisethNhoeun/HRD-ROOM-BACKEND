package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentAssign {
    private UUID assessmentAssignId;
    private Instant assignedAt;
    private UUID classroomId;
    private UUID assessmentId;
}
