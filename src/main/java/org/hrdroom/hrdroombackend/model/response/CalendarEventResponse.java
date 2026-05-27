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
public class CalendarEventResponse {
    private UUID calendarEventId;
    private String title;
    private String description;
    private Instant startAt;
    private Instant endAt;
    private UUID createdBy;
    private UUID assessmentId;
    private EventCategoryResponse category;
}
