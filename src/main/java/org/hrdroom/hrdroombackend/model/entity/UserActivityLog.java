package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserActivityLog {
    private UUID userActivityLogId;
    private String actionType;
    private String metadata;
    private Instant createdAt;
    private UUID userId;
}
