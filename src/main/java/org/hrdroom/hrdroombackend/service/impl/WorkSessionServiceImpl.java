package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.entity.WorkSession;
import org.hrdroom.hrdroombackend.model.request.WorkSessionRequest;
import org.hrdroom.hrdroombackend.model.response.WorkSessionResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.repository.WorkSessionRepository;
import org.hrdroom.hrdroombackend.service.WorkSessionService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkSessionServiceImpl implements WorkSessionService {

    private final WorkSessionRepository workSessionRepository;
    private final AssessmentRepository assessmentRepository;
    private final UserRepository userRepository;
    private final UserAuthenticated userAuthenticated;

    @Transactional
    @Override
    public WorkSessionResponse logWorkSession(WorkSessionRequest request) {
        Assessment assessment = assessmentRepository.findById(request.getAssessmentId());
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + request.getAssessmentId());
        }

        UUID userId = userAuthenticated.getCurrentUser().getUserId();

        WorkSession workSession = WorkSession.builder()
                .startedAt(request.getStartedAt())
                .endedAt(request.getEndedAt())
                .userId(userId)
                .assessmentId(request.getAssessmentId())
                .build();

        workSessionRepository.insert(workSession);

        return mapToResponse(workSession);
    }

    @Override
    public List<WorkSessionResponse> getMyWorkSessions(UUID assessmentId) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        List<WorkSession> sessions;
        if (assessmentId != null) {
            sessions = workSessionRepository.findByUserIdAndAssessmentId(userId, assessmentId);
        } else {
            sessions = workSessionRepository.findByUserId(userId);
        }
        return sessions.stream().map(this::mapToResponse).toList();
    }

    @Override
    public List<WorkSessionResponse> getWorkSessionsByAssessment(UUID assessmentId) {
        List<WorkSession> sessions = workSessionRepository.findByAssessmentId(assessmentId);
        return sessions.stream().map(this::mapToResponse).toList();
    }

    @Transactional
    @Override
    public void deleteWorkSession(UUID workSessionId) {
        WorkSession session = workSessionRepository.findById(workSessionId);
        if (session == null) {
            throw new ResourceNotFoundException("Work session not found");
        }
        workSessionRepository.delete(workSessionId);
    }

    private WorkSessionResponse mapToResponse(WorkSession session) {
        User user = userRepository.findUserById(session.getUserId());
        Assessment assessment = assessmentRepository.findById(session.getAssessmentId());
        
        long durationMinutes = Duration.between(session.getStartedAt(), session.getEndedAt()).toMinutes();

        return WorkSessionResponse.builder()
                .workSessionId(session.getWorkSessionId())
                .startedAt(session.getStartedAt())
                .endedAt(session.getEndedAt())
                .userId(session.getUserId())
                .studentName(user != null ? user.getFullName() : "Unknown")
                .assessmentId(session.getAssessmentId())
                .assessmentTitle(assessment != null ? assessment.getTitle() : "Unknown")
                .durationMinutes(durationMinutes)
                .status("Completed")
                .build();
    }
}
