package org.hrdroom.hrdroombackend.model.entity;

import lombok.*;
import org.hrdroom.hrdroombackend.model.enumeration.ResourceType;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionResource{
    private UUID submissionResourceId;
    private String fileName;
    private String resourceUrl;
    private String mimeType;
    private Long fileSize;
    private ResourceType resourceType;
    private Instant uploadedAt;
    private UUID submissionId;
}
