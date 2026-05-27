package org.hrdroom.hrdroombackend.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.hrdroom.hrdroombackend.model.entity.MeetingRoom;
import org.hrdroom.hrdroombackend.model.enumeration.MeetingRoomStatus;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomInviteRequest;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomPeerJoinRequest;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomRequest;
import org.hrdroom.hrdroombackend.model.response.MeetingActiveUserResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingParticipantResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomPeerPresenceResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomStatsResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomMemberDetailResponse;


import java.util.List;
import java.util.UUID;

public interface MeetingRoomService {
    MeetingRoom getMeetingRoomByAssessmentId(UUID assessmentId);
    void createMeetingRoom(MeetingRoomRequest req);
    MeetingRoom createAndReturnMeetingRoom(@Valid MeetingRoomRequest req);
    void updateMeetingRoomToClosed(UUID meetingRoomId);
    void reopenMeetingRoom(UUID meetingRoomId);
    void updateMeetingRoomByAssessmentId(UUID assessmentId, MeetingRoomStatus status);
    MeetingRoom findMeetingRoomById(UUID meetingRoomId);
    boolean canJoinMeetingRoom(UUID meetingRoomId);
    int countActiveParticipants(UUID meetingRoomId);

    List<MeetingRoom> getMyMeetingRoom(@Positive int page, @Positive int size);

    void joinMeetingRoom(UUID meetingRoomId);
    void leaveMeetingRoom(UUID meetingRoomId);
    List<MeetingParticipantResponse> getParticipants(UUID meetingRoomId);
    int inviteUsers(UUID meetingRoomId, @Valid MeetingRoomInviteRequest request);
    List<MeetingRoom> listMeetingRooms(MeetingRoomStatus status, @Positive int page, @Positive int size);

    MeetingRoomStatsResponse getStats(UUID meetingRoomId);
    List<MeetingActiveUserResponse> getActiveUsers(UUID meetingRoomId);
    List<MeetingRoomMemberDetailResponse> getEligibleMembers(UUID meetingRoomId);
    List<MeetingParticipantResponse> getSessionHistory(UUID meetingRoomId, @Positive int page, @Positive int size);
    MeetingRoomPeerPresenceResponse joinMeetingRoomPeer(UUID meetingRoomId, @Valid MeetingRoomPeerJoinRequest request);
    MeetingRoomPeerPresenceResponse leaveMeetingRoomPeer(UUID meetingRoomId);
    MeetingRoomPeerPresenceResponse getActivePeers(UUID meetingRoomId);

    String createLiveKitToken(UUID meetingRoomId);
}
