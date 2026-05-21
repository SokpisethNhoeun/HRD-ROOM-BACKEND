package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.MeetingRoom;
import org.hrdroom.hrdroombackend.model.enumeration.MeetingRoomStatus;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomInviteRequest;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomRequest;
import org.hrdroom.hrdroombackend.model.response.MeetingParticipantResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.MeetingRoomRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.service.MeetingRoomService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MeetingRoomServiceImpl implements MeetingRoomService {
    private static final int MAX_PAGE_SIZE = 100;

    private final MeetingRoomRepository meetingRoomRepository;
    private final AssessmentRepository assessmentRepository;
    private final UserRepository userRepository;
    private final UserAuthenticated userAuthenticated;

    @Override
    public MeetingRoom getMeetingRoomByAssessmentId(UUID assessmentId) {
        return meetingRoomRepository.getMeetingRoomByAssessmentId(assessmentId);
    }

    @Override
    public void createMeetingRoom(MeetingRoomRequest req) {
        meetingRoomRepository.createMeetingRoom(req);
    }

    @Override
    public MeetingRoom findMeetingRoomById(UUID meetingRoomId) {
            UUID userId = userAuthenticated.getCurrentUser().getUserId();
            if (!meetingRoomRepository.isActiveParticipant(meetingRoomId, userId)){
                throw new ResourceNotFoundException("you don't have permission to meeting room");
            }

            MeetingRoom meetingRoom =meetingRoomRepository.findMeetingRoomById(meetingRoomId);
            if(meetingRoom==null){
            throw  new ResourceNotFoundException("Meeting room not found");
            }

        return  meetingRoom;
    }

    @Override
    public boolean isActiveParticipant(UUID meetingRoomId) {
        UUID  userId = userAuthenticated.getCurrentUser().getUserId();
        return meetingRoomRepository.isActiveParticipant(meetingRoomId, userId);
    }

    @Override
    public int countActiveParticipants(UUID meetingRoomId) {
        UUID  userId = userAuthenticated.getCurrentUser().getUserId();
        if (!meetingRoomRepository.isActiveParticipant(meetingRoomId,userId)){
            throw new ResourceNotFoundException("you don't have permission to meeting room");
        }
        return meetingRoomRepository.countActiveParticipants(meetingRoomId, userId);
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
        updateMeetingRoomHelper(assessmentId);

        meetingRoomRepository.updateMeetingRoomStatusByAssessmentId(assessmentId, status);
    }

    @Override
    public MeetingRoom createAndReturnMeetingRoom(MeetingRoomRequest req) {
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

        meetingRoomRepository.insertMeetingRoom(req);
        return meetingRoomRepository.getMeetingRoomByAssessmentId(req.getAssessmentId());
    }

    @Override
    public void reopenMeetingRoom(UUID meetingRoomId) {
        updateMeetingRoomHelper(meetingRoomId);
        meetingRoomRepository.reopenMeetingRoom(meetingRoomId);
    }

    @Override
    public void joinMeetingRoom(UUID meetingRoomId) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();

        MeetingRoom room = meetingRoomRepository.findMeetingRoomById(meetingRoomId);
        if (room == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }
        if (room.getStatus() == MeetingRoomStatus.CLOSED) {
            throw new BadRequestException("Meeting room is closed");
        }
        if (meetingRoomRepository.isActiveParticipant(meetingRoomId, userId)) {
            throw new BadRequestException("You are already in this meeting room");
        }

        meetingRoomRepository.joinMeetingRoom(meetingRoomId, userId);
    }

    @Override
    public void leaveMeetingRoom(UUID meetingRoomId) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();

        int updated = meetingRoomRepository.leaveMeetingRoom(meetingRoomId, userId);
        if (updated == 0) {
            throw new BadRequestException("You are not currently in this meeting room");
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

}
