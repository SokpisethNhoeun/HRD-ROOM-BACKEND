package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.entity.WorkSession;
import org.hrdroom.hrdroombackend.model.enumeration.UserRole;
import org.hrdroom.hrdroombackend.model.request.WorkSessionRequest;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.response.WorkSessionResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.repository.WorkSessionRepository;
import org.hrdroom.hrdroombackend.service.WorkSessionService;
import org.hrdroom.hrdroombackend.utils.RedisCacheUtils;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkSessionServiceImpl implements WorkSessionService {

    private final WorkSessionRepository workSessionRepository;
    private final AssessmentRepository assessmentRepository;
    private final UserRepository userRepository;
    private final UserAuthenticated userAuthenticated;
    private final RedisCacheUtils redisCacheUtils;

    private static final String REDIS_KEY_PREFIX = "work_session:";

    @Override
    public List<WorkSessionResponse> getMyWorkSessions(UUID assessmentId) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        List<WorkSession> sessions;
        if (assessmentId != null) {
            sessions = workSessionRepository.findByUserIdAndAssessmentId(userId, assessmentId);
        } else {
            sessions = workSessionRepository.findByUserId(userId);
        }

        if (assessmentId != null) {
            String redisKey = REDIS_KEY_PREFIX + userId + ":" + assessmentId;
            Instant startTime = redisCacheUtils.get(redisKey, Instant.class);
            if (startTime != null) {
                WorkSession activeSession = WorkSession.builder()
                        .startedAt(startTime)
                        .userId(userId)
                        .assessmentId(assessmentId)
                        .build();
                List<WorkSessionResponse> responses = new ArrayList<>(sessions.stream().map(this::mapToResponse).toList());
                responses.add(mapToResponse(activeSession));
                return responses;
            }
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

    @Transactional
    @Override
    public WorkSessionResponse endLogWorkSession(WorkSessionRequest workSessionRequest) {
        UUID userId = getCurrentStudentId();
        String redisKey = REDIS_KEY_PREFIX + userId + ":" + workSessionRequest.getAssessmentId();
        
        Instant startTime = redisCacheUtils.get(redisKey, Instant.class);

        if (startTime == null) {
            throw new ResourceNotFoundException("No active work session found for this assessment or it has expired");
        }

        Instant now = ZonedDateTime.now(ZoneId.of("Asia/Phnom_Penh")).toInstant();
        
        WorkSession workSession = WorkSession.builder()
                .startedAt(startTime)
                .endedAt(now)
                .userId(userId)
                .assessmentId(workSessionRequest.getAssessmentId())
                .build();

        workSessionRepository.insert(workSession);
        redisCacheUtils.delete(redisKey);

        return mapToResponse(workSession);
    }

    @Override
    public WorkSessionResponse startLogWorkSession(WorkSessionRequest workSessionRequest) {
        UUID userId = getCurrentStudentId();
        String redisKey = REDIS_KEY_PREFIX + userId + ":" + workSessionRequest.getAssessmentId();
        
        if (redisCacheUtils.hasKey(redisKey)) {
            throw new BadRequestException("A work session is already in progress for this assessment");
        }

        Assessment assessment = assessmentRepository.findById(workSessionRequest.getAssessmentId());
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + workSessionRequest.getAssessmentId());
        }

        Instant now = ZonedDateTime.now(ZoneId.of("Asia/Phnom_Penh")).toInstant();

        redisCacheUtils.save(redisKey, now, Duration.ofDays(1));

        WorkSession workSession = WorkSession.builder()
                .startedAt(now)
                .assessmentId(workSessionRequest.getAssessmentId())
                .userId(userId)
                .build();

        return mapToResponse(workSession);
    }

    private UUID getCurrentStudentId() {
        UserResponse currentUser = userAuthenticated.getCurrentUser();
        if (!UserRole.STUDENT.getValue().equalsIgnoreCase(currentUser.getRole())) {
            throw new ForbiddenAccessException("Only students can track work sessions");
        }
        return currentUser.getUserId();
    }

    private WorkSessionResponse mapToResponse(WorkSession session) {
        User user = userRepository.findUserById(session.getUserId());
        Assessment assessment = assessmentRepository.findById(session.getAssessmentId());
        
        Long durationMinutes = null;
        if (session.getStartedAt() != null && session.getEndedAt() != null) {
            durationMinutes = Duration.between(session.getStartedAt(), session.getEndedAt()).toMinutes();
        }

        return WorkSessionResponse.builder()
                .workSessionId(session.getWorkSessionId())
                .startedAt(session.getStartedAt())
                .endedAt(session.getEndedAt())
                .userId(session.getUserId())
                .studentName(user != null ? user.getFullName() : "Unknown")
                .assessmentId(session.getAssessmentId())
                .assessmentTitle(assessment != null ? assessment.getTitle() : "Unknown")
                .durationMinutes(durationMinutes)
                .status(session.getEndedAt() == null ? "In Progress" : "Completed")
                .build();
    }
}
