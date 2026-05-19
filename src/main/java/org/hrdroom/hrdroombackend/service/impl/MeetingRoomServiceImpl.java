package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.MeetingRoom;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomRequest;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.MeetingRoomRepository;
import org.hrdroom.hrdroombackend.service.MeetingRoomService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MeetingRoomServiceImpl implements MeetingRoomService {
    private final MeetingRoomRepository meetingRoomRepository;
    private final AssessmentRepository assessmentRepository;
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
    public MeetingRoom findMeetingRoomById(UUID roomId, UUID userId) {
            if (!meetingRoomRepository.isActiveParticipant(roomId, userId)){
                throw new ResourceNotFoundException("you don't have permission to meeting room");
            }

            MeetingRoom meetingRoom =meetingRoomRepository.findMeetingRoomById(roomId);
            if(meetingRoom==null){
            throw  new ResourceNotFoundException("Meeting room not found");
            }

        return  meetingRoom;
    }

    @Override
    public boolean isActiveParticipant(UUID roomId, UUID userId) {
        return meetingRoomRepository.isActiveParticipant(roomId, userId);
    }

    @Override
    public int countActiveParticipants(UUID roomId,UUID userId) {
        if (!meetingRoomRepository.isActiveParticipant(roomId, userId)){
            throw new ResourceNotFoundException("you don't have permission to meeting room");
        }
        return meetingRoomRepository.countActiveParticipants(roomId, userId);
    }

    @Override
    public void updateMeetingRoomToClosed(UUID meetingRoomId) {
        MeetingRoom room = meetingRoomRepository.findMeetingRoomById(meetingRoomId);
        if (room == null) {
            throw new ResourceNotFoundException("Meeting room not found");
        }

        Assessment assessment = assessmentRepository.findById(room.getAssessmentId());
        UUID currentUserId = userAuthenticated.getCurrentUser().getUserId();

        if (assessment == null || !assessment.getUserId().equals(currentUserId)) {
            throw new ForbiddenAccessException("Only the assessment owner can close this meeting room");
        }

        meetingRoomRepository.updateMeetingRoom(meetingRoomId);
    }

}
