package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.entity.MeetingRoom;
import org.hrdroom.hrdroombackend.model.enumeration.MeetingRoomStatus;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomRequest;


import java.util.UUID;

public interface MeetingRoomService {
    MeetingRoom getMeetingRoomByAssessmentId(UUID assessmentId);
    void createMeetingRoom(MeetingRoomRequest req);
    void updateMeetingRoomToClosed(UUID meetingRoomId);
    void updateMeetingRoomByAssessmentId(UUID assessmentId, MeetingRoomStatus status);
    MeetingRoom findMeetingRoomById(UUID meetingRoomId);
    boolean isActiveParticipant(UUID meetingRoomId);
    int countActiveParticipants(UUID meetingRoomId);
}
