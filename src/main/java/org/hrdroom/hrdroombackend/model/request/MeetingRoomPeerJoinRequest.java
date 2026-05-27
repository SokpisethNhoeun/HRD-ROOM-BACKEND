package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeetingRoomPeerJoinRequest {
    @NotBlank(message = "peerId" + ValidationUtils.Messages.IS_REQUIRED)
    @Size(max = 255, message = "peerId must not exceed 255 characters")
    private String peerId;
}
