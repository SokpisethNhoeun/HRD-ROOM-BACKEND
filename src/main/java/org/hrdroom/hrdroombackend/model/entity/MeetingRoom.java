package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.MeetingRoomStatus;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeetingRoom {
    private UUID meetingRoomId;
    private String title;
    private MeetingRoomStatus status;
    private Instant closesAt;
    private Instant createdAt;
    private Assessment assessment;
}
