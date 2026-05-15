package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Data @NoArgsConstructor
@AllArgsConstructor @Builder
public class Role {
    private UUID roleId;
    private String roleName;
    private String description;
    private Instant createdAt;
    private Instant updatedAt;
}
