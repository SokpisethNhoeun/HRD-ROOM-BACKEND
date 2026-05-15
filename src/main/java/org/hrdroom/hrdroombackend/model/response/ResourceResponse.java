package org.hrdroom.hrdroombackend.model.response;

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
public class ResourceResponse {
    private UUID resourceId;
    private String fileName;
    private String resourcesUrl;
    private ResourceType resourceType;
    private Double fileSizeKb; // Formatted logic
}
