package org.hrdroom.hrdroombackend.model.request;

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
public class WorkSessionRequest {
    private UUID assessmentId;
    private Instant startedAt;
    private Instant endedAt;
}
