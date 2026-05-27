package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeetingRoomInviteRequest {
    @NotEmpty(message = "userIds is required")
    @Size(max = 100, message = "cannot invite more than 100 users at a time")
    private List<UUID> userIds;
}
