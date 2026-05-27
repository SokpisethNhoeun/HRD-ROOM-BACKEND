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
public class WorkSession {
    private UUID workSessionId;
    private Instant startedAt;
    private Instant endedAt;
    private UUID assessmentId;
    private UUID userId;
}
