package org.hrdroom.hrdroombackend.model.response;

import lombok.Data;

import java.util.UUID;

@Data
public class MeetingRoomMemberDetailResponse {
    private UUID userId;
    private String username;
    private String firstName;
    private String lastName;
    private String classroomName;
    private String profileImage;
}
