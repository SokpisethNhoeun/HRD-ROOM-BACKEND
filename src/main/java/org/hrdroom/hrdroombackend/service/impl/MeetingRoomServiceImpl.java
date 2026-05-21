package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.MeetingRoom;
import org.hrdroom.hrdroombackend.model.enumeration.MeetingRoomStatus;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomRequest;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.MeetingRoomRepository;
import org.hrdroom.hrdroombackend.service.MeetingRoomService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;

import java.util.List;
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

}
