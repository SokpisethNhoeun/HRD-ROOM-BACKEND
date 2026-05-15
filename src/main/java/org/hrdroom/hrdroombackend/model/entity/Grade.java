package org.hrdroom.hrdroombackend.model.entity;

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
public class Grade {
    private UUID gradeId;
    private Double score;
    private String feedback;
    private Instant gradedAt;
    private UUID userId;
    private UUID submissionId;
}
