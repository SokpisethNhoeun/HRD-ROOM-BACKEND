package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    private UUID chatMessageId;
    private String content;
    private Instant createdAt;
    private UUID meetingRoomId;
    private UUID userId;

}
