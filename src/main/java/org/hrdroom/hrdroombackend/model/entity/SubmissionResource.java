package org.hrdroom.hrdroombackend.model.entity;

import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hrdroom.hrdroombackend.model.enumeration.ResourceType;

import java.time.Instant;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SubmissionResource extends Resource {
    private UUID submissionResourceId;
    private Instant uploadedAt;
    private UUID submissionId;
}
