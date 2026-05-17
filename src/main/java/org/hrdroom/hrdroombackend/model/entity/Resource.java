package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.ResourceType;

import java.time.Instant;
import java.util.UUID;

public class Resource{
    protected String fileName;
    protected String resourcesUrl;
    protected String mimeType;
    protected Integer fileSizeByes;
    protected ResourceType resourceType;
    protected Instant updatedAt;
    protected Instant createdAt;
}
