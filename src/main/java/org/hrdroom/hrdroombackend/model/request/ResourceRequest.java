package org.hrdroom.hrdroombackend.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.ResourceType;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResourceRequest {
    private String fileName;
    private String resourcesUrl;
    private String mimeType;
    private Integer fileSizeByes;
    private ResourceType resourceType;
    private UUID parentId; // Could be taskId or submissionId
}
