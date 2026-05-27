package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hrdroom.hrdroombackend.model.enumeration.ResourceType;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Resource {
    protected String fileName;
    protected String resourceUrl;
    protected String mimeType;
    protected Long fileSize;
    protected ResourceType resourceType;
    protected Instant updatedAt;
    protected Instant createdAt;
}
