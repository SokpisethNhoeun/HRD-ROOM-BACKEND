package org.hrdroom.hrdroombackend.model.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.MeetingRoomStatus;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeetingRoom {
    private UUID meetingRoomId;
    private String title;
    private MeetingRoomStatus status;
    private Instant closedAt;
    private Instant createdAt;
    private UUID taskId;
}
