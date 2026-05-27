package org.hrdroom.hrdroombackend.model.entity;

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
public class CalendarEvent {
    private UUID calendarEventId;
    private String title;
    private String description;
    private Instant startAt;
    private Instant endAt;
    private Instant updatedAt;
    private Instant createdAt;
    private UUID userId;
    private UUID assessmentId;
    private UUID categoryId;
}
