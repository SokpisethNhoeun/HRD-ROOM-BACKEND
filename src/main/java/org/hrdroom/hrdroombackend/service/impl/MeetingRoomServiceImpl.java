package org.hrdroom.hrdroombackend.service.impl;


import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.MeetingRoom;
import org.hrdroom.hrdroombackend.model.enumeration.MeetingRoomPeerEventType;
import org.hrdroom.hrdroombackend.model.enumeration.MeetingRoomStatus;
import org.hrdroom.hrdroombackend.model.enumeration.UserRole;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomInviteRequest;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomPeerJoinRequest;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomRequest;
import org.hrdroom.hrdroombackend.model.response.MeetingActiveUserResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingParticipantResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomPeerEventResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomPeerPresenceResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomPeerResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomPresenceResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomStatsResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomMemberDetailResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.MeetingRoomRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.service.ClassroomService;
import org.hrdroom.hrdroombackend.service.MeetingRoomService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MeetingRoomServiceImpl implements MeetingRoomService {
    @Value("${livekit.api-key:}")
    private String liveKitApiKey;

    @Value("${livekit.api-secret:}")
    private String liveKitApiSecret;

    @Value("${livekit.token-ttl-seconds:3600}")
    private long liveKitTokenTtlSeconds;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String LIVEKIT_JWT_ALGORITHM = "HmacSHA256";

    private final MeetingRoomRepository meetingRoomRepository;
    private final AssessmentRepository assessmentRepository;
    private final UserRepository userRepository;
    private final UserAuthenticated userAuthenticated;
    private final SimpMessagingTemplate messagingTemplate;
    private final ClassroomService classroomService;
    private final ObjectMapper objectMapper;

    @Override
    public MeetingRoom getMeetingRoomByAssessmentId(UUID assessmentId) {
        MeetingRoom meetingRoom = meetingRoomRepository.getMeetingRoomByAssessmentId(assessmentId);
        if (meetingRoom == null) {
            throw new ResourceNotFoundException("Meeting room not found for this assessment");
        }
        assertCanViewMeetingRoom(meetingRoom.getMeetingRoomId());
        return meetingRoom;
    }

    @Override
    public void createMeetingRoom(MeetingRoomRequest req) {
        Assessment assessment = assessmentRepository.findById(req.getAssessmentId());
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found");
        }

        UUID currentUserId = userAuthenticated.getCurrentUser().getUserId();
        if (!assessment.getUserId().equals(currentUserId)) {
            throw new ForbiddenAccessException("Only the assessment owner can create a meeting room");
        }

        if (meetingRoomRepository.getMeetingRoomByAssessmentId(req.getAssessmentId()) != null) {
            throw new BadRequestException("A meeting room already exists for this assessment");
        }

        meetingRoomRepository.createMeetingRoom(req);
    }

    @Override
    public MeetingRoom findMeetingRoomById(UUID meetingRoomId) {
        assertCanViewMeetingRoom(meetingRoomId);

        MeetingRoom meetingRoom = meetingRoomRepository.findMeetingRoomById(meetingRoomId);
        if (meetingRoom == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }
        return meetingRoom;
    }

    @Override
    public boolean canJoinMeetingRoom(UUID meetingRoomId) {
        UserResponse current = userAuthenticated.getCurrentUser();
        if (isTeacher(current)) return true;
        UUID academicYearId = current.getActiveAcademicYearId().getAcademicYearId();
        return meetingRoomRepository.canJoinMeetingRoom(meetingRoomId, academicYearId, current.getUserId());
    }

    @Override
    public int countActiveParticipants(UUID meetingRoomId) {
        UserResponse current = userAuthenticated.getCurrentUser();
        assertCanViewMeetingRoom(meetingRoomId);
        return meetingRoomRepository.countActiveParticipants(meetingRoomId, current.getUserId());
    }

    private boolean isTeacher(UserResponse user) {
        return user != null && UserRole.TEACHER.getValue().equalsIgnoreCase(user.getRole());
    }

    private void assertCanViewMeetingRoom(UUID meetingRoomId) {
        UserResponse current = userAuthenticated.getCurrentUser();
        if (isTeacher(current)) return;
        if (current.getActiveAcademicYearId() == null) {
            throw new ForbiddenAccessException("Academic year not assigned");
        }
        UUID academicYearId = current.getActiveAcademicYearId().getAcademicYearId();
        if (!meetingRoomRepository.canJoinMeetingRoom(meetingRoomId, academicYearId, current.getUserId())) {
            throw new ForbiddenAccessException("You don't have permission to view this meeting room");
        }
    }

    private void broadcastPresence(UUID meetingRoomId) {
        List<MeetingActiveUserResponse> activeUsers = meetingRoomRepository.findActiveUsers(meetingRoomId);
        MeetingRoomPresenceResponse payload = MeetingRoomPresenceResponse.builder()
                .activeCount(activeUsers.size())
                .activeUsers(activeUsers)
                .build();
        messagingTemplate.convertAndSend("/topic/meeting-room/" + meetingRoomId + "/presence", payload);
    }

    private MeetingRoomPeerPresenceResponse buildPeerPresence(UUID meetingRoomId) {
        List<MeetingRoomPeerResponse> activePeers = meetingRoomRepository.findActivePeers(meetingRoomId);
        return MeetingRoomPeerPresenceResponse.builder()
                .activeCount(activePeers.size())
                .peers(activePeers)
                .build();
    }

    private void broadcastPeerEvent(UUID meetingRoomId,
                                    MeetingRoomPeerEventType type,
                                    MeetingRoomPeerResponse peer,
                                    MeetingRoomPeerPresenceResponse presence) {
        MeetingRoomPeerEventResponse payload = MeetingRoomPeerEventResponse.builder()
                .type(type)
                .peer(peer)
                .activeCount(presence.getActiveCount())
                .peers(presence.getPeers())
                .build();
        messagingTemplate.convertAndSend("/topic/meeting-room/" + meetingRoomId + "/peers", payload);
    }

    private MeetingRoom getJoinableMeetingRoom(UUID meetingRoomId, UserResponse current) {
        MeetingRoom room = meetingRoomRepository.findMeetingRoomById(meetingRoomId);
        if (room == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }
        if (room.getStatus() == MeetingRoomStatus.CLOSED) {
            throw new BadRequestException("Meeting room is closed");
        }
        if (!isTeacher(current)) {
            UUID academicYearId = current.getActiveAcademicYearId().getAcademicYearId();
            if (!meetingRoomRepository.canJoinMeetingRoom(meetingRoomId, academicYearId, current.getUserId())) {
                throw new ForbiddenAccessException("You are not allowed to join this meeting room");
            }
        }
        return room;
    }

    private String normalizePeerId(String peerId) {
        if (peerId == null || peerId.isBlank()) {
            throw new BadRequestException("peerId is required");
        }
        String normalized = peerId.trim();
        if (normalized.length() > 255) {
            throw new BadRequestException("peerId must not exceed 255 characters");
        }
        return normalized;
    }

    @Override
    public List<MeetingRoom> getMyMeetingRoom(int page, int size) {
        UUID  userId = userAuthenticated.getCurrentUser().getUserId();
        int  offset = (page - 1) * size;
        return meetingRoomRepository.getMyMeetingRoom(offset,size,userId);
    }

    @Override
    public void updateMeetingRoomToClosed(UUID meetingRoomId) {

        updateMeetingRoomHelper(meetingRoomId);

        meetingRoomRepository.updateMeetingRoomToClosed(meetingRoomId);
    }

    private void updateMeetingRoomHelper(UUID meetingRoomId){
        MeetingRoom room = meetingRoomRepository.findMeetingRoomById(meetingRoomId);
        if (room == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }

        Assessment assessment = assessmentRepository.findById(room.getAssessmentId());
        UUID currentUserId = userAuthenticated.getCurrentUser().getUserId();

        if (assessment == null || !assessment.getUserId().equals(currentUserId)) {
            throw new ForbiddenAccessException("Only the assessment owner can close this meeting room");
        }
    }

    @Override
    public void updateMeetingRoomByAssessmentId(UUID assessmentId, MeetingRoomStatus status) {
        Assessment assessment = assessmentRepository.findById(assessmentId);
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found");
        }

        UUID currentUserId = userAuthenticated.getCurrentUser().getUserId();
        if (!assessment.getUserId().equals(currentUserId)) {
            throw new ForbiddenAccessException("Only the assessment owner can update this meeting room");
        }

        if (meetingRoomRepository.getMeetingRoomByAssessmentId(assessmentId) == null) {
            throw new ResourceNotFoundException("Meeting room not found for this assessment");
        }

        meetingRoomRepository.updateMeetingRoomStatusByAssessmentId(assessmentId, status);
    }

    @Override
    public void reopenMeetingRoom(UUID meetingRoomId) {
        updateMeetingRoomHelper(meetingRoomId);
        meetingRoomRepository.reopenMeetingRoom(meetingRoomId);
    }

    @Override
    public void joinMeetingRoom(UUID meetingRoomId) {
        UserResponse current = userAuthenticated.getCurrentUser();
        UUID userId = current.getUserId();
        getJoinableMeetingRoom(meetingRoomId, current);
        if (meetingRoomRepository.countActiveParticipants(meetingRoomId, userId) > 0) {
            throw new BadRequestException("You are already in this meeting room");
        }

        meetingRoomRepository.joinMeetingRoom(meetingRoomId, userId);
        broadcastPresence(meetingRoomId);
    }

    @Override
    public void leaveMeetingRoom(UUID meetingRoomId) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        MeetingRoomPeerResponse leavingPeer = meetingRoomRepository.findActivePeerByUser(meetingRoomId, userId);

        int updated = meetingRoomRepository.leaveMeetingRoom(meetingRoomId, userId);
        if (updated == 0) {
            throw new BadRequestException("You are not currently in this meeting room");
        }
        broadcastPresence(meetingRoomId);
        if (leavingPeer != null) {
            MeetingRoomPeerPresenceResponse presence = buildPeerPresence(meetingRoomId);
            broadcastPeerEvent(meetingRoomId, MeetingRoomPeerEventType.LEFT, leavingPeer, presence);
        }
    }

    @Override
    public List<MeetingParticipantResponse> getParticipants(UUID meetingRoomId) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();

        MeetingRoom room = meetingRoomRepository.findMeetingRoomById(meetingRoomId);
        if (room == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }

        Assessment assessment = assessmentRepository.findById(room.getAssessmentId());
        boolean isOwner = assessment != null && assessment.getUserId().equals(userId);
        boolean isMember = meetingRoomRepository.hasParticipantRecord(meetingRoomId, userId);

        if (!isOwner && !isMember) {
            throw new ForbiddenAccessException("You don't have access to this meeting room");
        }

        return meetingRoomRepository.findParticipants(meetingRoomId);
    }

    @Override
    public int inviteUsers(UUID meetingRoomId, MeetingRoomInviteRequest request) {
        MeetingRoom room = meetingRoomRepository.findMeetingRoomById(meetingRoomId);
        if (room == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }

        Assessment assessment = assessmentRepository.findById(room.getAssessmentId());
        UUID currentUserId = userAuthenticated.getCurrentUser().getUserId();
        if (assessment == null || !assessment.getUserId().equals(currentUserId)) {
            throw new ForbiddenAccessException("Only the assessment owner can invite users");
        }
        if (room.getStatus() == MeetingRoomStatus.CLOSED) {
            throw new BadRequestException("Cannot invite users to a closed meeting room");
        }

        Set<UUID> unique = new HashSet<>();
        for (UUID userId : request.getUserIds()) {
            if (userId != null) unique.add(userId);
        }
        if (unique.isEmpty()) {
            throw new BadRequestException("userIds must contain at least one valid id");
        }

        for (UUID userId : unique) {
            if (userRepository.findUserById(userId) == null) {
                throw new BadRequestException("User not found: " + userId);
            }
        }

        int invited = 0;
        for (UUID userId : unique) {
            if (!meetingRoomRepository.hasParticipantRecord(meetingRoomId, userId)) {
                meetingRoomRepository.joinMeetingRoom(meetingRoomId, userId);
                invited++;
            }
        }
        return invited;
    }

    @Override
    public List<MeetingRoom> listMeetingRooms(MeetingRoomStatus status, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        long offsetLong = (long) (safePage - 1) * safeSize;
        int offset = offsetLong > Integer.MAX_VALUE ? 0 : (int) offsetLong;
        if (status == null) {
            return meetingRoomRepository.listMeetingRooms(offset, safeSize);
        }
        return meetingRoomRepository.listMeetingRoomsByStatus(status, offset, safeSize);
    }

    @Override
    public MeetingRoomStatsResponse getStats(UUID meetingRoomId) {
        if (meetingRoomRepository.findMeetingRoomById(meetingRoomId) == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }
        assertCanViewMeetingRoom(meetingRoomId);
        return MeetingRoomStatsResponse.builder()
                .totalMembers(meetingRoomRepository.countTotalEligibleMembers(meetingRoomId))
                .activeCount(meetingRoomRepository.countActiveInRoom(meetingRoomId))
                .build();
    }

    @Override
    public List<MeetingActiveUserResponse> getActiveUsers(UUID meetingRoomId) {
        if (meetingRoomRepository.findMeetingRoomById(meetingRoomId) == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }
        assertCanViewMeetingRoom(meetingRoomId);
        return meetingRoomRepository.findActiveUsers(meetingRoomId);
    }

    @Override
    public List<MeetingRoomMemberDetailResponse> getEligibleMembers(UUID meetingRoomId) {

        if (meetingRoomRepository.findMeetingRoomById(meetingRoomId) == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }
        assertCanViewMeetingRoom(meetingRoomId);
        List<MeetingRoomMemberDetailResponse> members =  meetingRoomRepository.findEligibleMembers(meetingRoomId);

        members.stream().map( member -> {
            member.setClassroomName(
                    classroomService.getClassroomById(UUID.fromString(member.getClassroomName())).getClassName());
            return member;
        }).toList();


        return members;
    }

    @Override
    public List<MeetingParticipantResponse> getSessionHistory(UUID meetingRoomId, int page, int size) {
        if (meetingRoomRepository.findMeetingRoomById(meetingRoomId) == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }
        assertCanViewMeetingRoom(meetingRoomId);
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        long offsetLong = (long) (safePage - 1) * safeSize;
        int offset = offsetLong > Integer.MAX_VALUE ? 0 : (int) offsetLong;
        return meetingRoomRepository.findSessionHistory(meetingRoomId, offset, safeSize);
    }

    @Override
    public MeetingRoomPeerPresenceResponse joinMeetingRoomPeer(UUID meetingRoomId, MeetingRoomPeerJoinRequest request) {
        UserResponse current = userAuthenticated.getCurrentUser();
        UUID userId = current.getUserId();
        String peerId = normalizePeerId(request.getPeerId());

        getJoinableMeetingRoom(meetingRoomId, current);

        if (meetingRoomRepository.countActivePeerIdOwnedByOtherUser(meetingRoomId, peerId, userId) > 0) {
            throw new BadRequestException("peerId is already active in this meeting room");
        }

        if (meetingRoomRepository.countActiveParticipants(meetingRoomId, userId) > 0) {
            meetingRoomRepository.updateActivePeerId(meetingRoomId, userId, peerId);
        } else {
            meetingRoomRepository.joinMeetingRoomWithPeer(meetingRoomId, userId, peerId);
        }

        MeetingRoomPeerResponse joinedPeer = meetingRoomRepository.findActivePeerByUser(meetingRoomId, userId);
        MeetingRoomPeerPresenceResponse presence = buildPeerPresence(meetingRoomId);
        broadcastPresence(meetingRoomId);
        broadcastPeerEvent(meetingRoomId, MeetingRoomPeerEventType.JOINED, joinedPeer, presence);
        return presence;
    }

    @Override
    public MeetingRoomPeerPresenceResponse leaveMeetingRoomPeer(UUID meetingRoomId) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        MeetingRoomPeerResponse leavingPeer = meetingRoomRepository.findActivePeerByUser(meetingRoomId, userId);

        int updated = meetingRoomRepository.leaveMeetingRoom(meetingRoomId, userId);
        if (updated == 0) {
            throw new BadRequestException("You are not currently in this meeting room");
        }

        MeetingRoomPeerPresenceResponse presence = buildPeerPresence(meetingRoomId);
        broadcastPresence(meetingRoomId);
        if (leavingPeer != null) {
            broadcastPeerEvent(meetingRoomId, MeetingRoomPeerEventType.LEFT, leavingPeer, presence);
        } else {
            broadcastPeerEvent(meetingRoomId, MeetingRoomPeerEventType.SYNC, null, presence);
        }
        return presence;
    }

    @Override
    public MeetingRoomPeerPresenceResponse getActivePeers(UUID meetingRoomId) {
        if (meetingRoomRepository.findMeetingRoomById(meetingRoomId) == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }
        assertCanViewMeetingRoom(meetingRoomId);
        return buildPeerPresence(meetingRoomId);
    }

    @Override
    public String createLiveKitToken(UUID meetingRoomId) {
        String apiKey = liveKitApiKey == null ? "" : liveKitApiKey.trim();
        String apiSecret = liveKitApiSecret == null ? "" : liveKitApiSecret.trim();
        if (isBlank(apiKey) || isBlank(apiSecret)) {
            throw new BadRequestException("LiveKit is not configured");
        }

        MeetingRoom room = meetingRoomRepository.findMeetingRoomById(meetingRoomId);
        if (room == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }
        if (room.getStatus() == MeetingRoomStatus.CLOSED) {
            throw new BadRequestException("Meeting room is closed");
        }
        assertCanViewMeetingRoom(meetingRoomId);

        UserResponse current = userAuthenticated.getCurrentUser();
        long now = Instant.now().getEpochSecond();
        long ttl = liveKitTokenTtlSeconds > 0 ? liveKitTokenTtlSeconds : 3600;

        Map<String, Object> videoGrant = new LinkedHashMap<>();
        videoGrant.put("roomJoin", true);
        videoGrant.put("room", meetingRoomId.toString());
        videoGrant.put("canPublish", true);
        videoGrant.put("canSubscribe", true);
        videoGrant.put("canPublishData", true);

        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("iss", apiKey);
        claims.put("sub", current.getUserId().toString());
        claims.put("name", liveKitDisplayName(current));
        claims.put("iat", now);
        claims.put("nbf", now - 10);
        claims.put("exp", now + ttl);
        claims.put("video", videoGrant);

        return signLiveKitJwt(claims, apiSecret);
    }
    private String signLiveKitJwt(Map<String, Object> claims, String apiSecret) {
        try {
            Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
            String encodedHeader = base64Url(objectMapper.writeValueAsBytes(header));
            String encodedClaims = base64Url(objectMapper.writeValueAsBytes(claims));
            String signingInput = encodedHeader + "." + encodedClaims;

            Mac mac = Mac.getInstance(LIVEKIT_JWT_ALGORITHM);
            mac.init(new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), LIVEKIT_JWT_ALGORITHM));
            String signature = base64Url(mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8)));
            return signingInput + "." + signature;
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to encode LiveKit token", e);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to sign LiveKit token", e);
        }
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String liveKitDisplayName(UserResponse user) {
        if (!isBlank(user.getFullName())) return user.getFullName();
        String name = String.join(" ",
                user.getFirstName() == null ? "" : user.getFirstName(),
                user.getLastName() == null ? "" : user.getLastName()).trim();
        if (!name.isBlank()) return name;
        if (!isBlank(user.getUsername())) return user.getUsername();
        return user.getUserId().toString();
    }



    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
