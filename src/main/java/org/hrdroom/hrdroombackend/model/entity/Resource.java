package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.ResourceType;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resource {
    private UUID taskResourceId; // or submissionResourceId
    private String fileName;
    private String resourcesUrl;
    private String mimeType;
    private Integer fileSizeByes;
    private ResourceType resourceType; // ENUM
    private Instant updatedAt;
    private Instant createdAt;
    private UUID taskId; // or submissionId
}
