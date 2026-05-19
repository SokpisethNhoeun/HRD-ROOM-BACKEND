package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.entity.MeetingRoom;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomRequest;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

public interface MeetingRoomService {
    MeetingRoom getMeetingRoomByAssessmentId(UUID assessmentId);
    void createMeetingRoom(MeetingRoomRequest req);
    void updateMeetingRoomToClosed(@PathVariable UUID meetingRoomId);
    MeetingRoom findMeetingRoomById(UUID roomId,UUID userId);

    boolean isActiveParticipant(UUID roomId, UUID userId);
    int countActiveParticipants(UUID roomId, UUID userId);



}
