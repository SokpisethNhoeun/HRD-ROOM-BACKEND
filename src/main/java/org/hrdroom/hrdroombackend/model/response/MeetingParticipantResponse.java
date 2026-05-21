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
public class MeetingParticipantResponse {
    private UUID meetingParticipantSessionId;
    private UUID userId;
    private String username;
    private String firstName;
    private String lastName;
    private String profileImage;
    private Instant joinedAt;
    private Instant leftAt;
}
