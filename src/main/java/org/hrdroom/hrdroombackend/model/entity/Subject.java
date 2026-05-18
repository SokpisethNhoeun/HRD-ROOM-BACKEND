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
public class Subject {
    private UUID subjectId;
    private String subjectName;
    private String description;
    private boolean isDeleted;
    private Instant createdAt;
    private Instant updatedAt;
}
