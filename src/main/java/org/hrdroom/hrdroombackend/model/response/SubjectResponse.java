package org.hrdroom.hrdroombackend.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SubjectResponse {
    private UUID subjectId;
    private String subjectName;
    private String description;
    private Instant createdAt;
    private Instant updatedAt;
}
