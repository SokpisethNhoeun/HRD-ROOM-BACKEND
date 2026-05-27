package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventCategoryResponse {
    private UUID categoryId;
    private String name;
    private String colorCode;
    private UUID userId;
    private Instant createdAt;
    private Instant updatedAt;
}
