package org.hrdroom.hrdroombackend.service.impl;

import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.entity.WorkSession;
import org.hrdroom.hrdroombackend.model.request.WorkSessionRequest;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.response.WorkSessionResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.repository.WorkSessionRepository;
import org.hrdroom.hrdroombackend.utils.RedisCacheUtils;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkSessionServiceImplTest {

    @Mock
    private WorkSessionRepository workSessionRepository;
    @Mock
    private AssessmentRepository assessmentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserAuthenticated userAuthenticated;
    @Mock
    private RedisCacheUtils redisCacheUtils;

    @InjectMocks
    private WorkSessionServiceImpl workSessionService;

    private UUID userId;
    private UUID assessmentId;
    private WorkSessionRequest request;
    private String redisKey;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        assessmentId = UUID.randomUUID();
        request = WorkSessionRequest.builder()
                .assessmentId(assessmentId)
                .build();
        redisKey = "work_session:" + userId + ":" + assessmentId;
    }

    @Test
    void startLogWorkSession_shouldCacheInRedis() {
        UserResponse userResponse = UserResponse.builder().userId(userId).build();
        when(userAuthenticated.getCurrentUser()).thenReturn(userResponse);
        when(redisCacheUtils.hasKey(redisKey)).thenReturn(false);
        when(assessmentRepository.findById(assessmentId)).thenReturn(Assessment.builder().assessmentId(assessmentId).title("Test").build());
        when(userRepository.findUserById(userId)).thenReturn(User.builder().userId(userId).firstName("Test").lastName("User").build());

        WorkSessionResponse response = workSessionService.startLogWorkSession(request);

        assertNotNull(response);
        assertEquals(assessmentId, response.getAssessmentId());
        assertEquals("In Progress", response.getStatus());
        verify(redisCacheUtils).save(eq(redisKey), any(Instant.class), eq(Duration.ofDays(1)));
        verify(workSessionRepository, never()).insert(any(WorkSession.class));
    }

    @Test
    void startLogWorkSession_shouldThrowIfAlreadyInRedis() {
        UserResponse userResponse = UserResponse.builder().userId(userId).build();
        when(userAuthenticated.getCurrentUser()).thenReturn(userResponse);
        when(redisCacheUtils.hasKey(redisKey)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> workSessionService.startLogWorkSession(request));
    }

    @Test
    void endLogWorkSession_shouldStoreInDbAndDeleteFromRedis() {
        UserResponse userResponse = UserResponse.builder().userId(userId).build();
        Instant startTime = Instant.now().minusSeconds(3600);

        when(userAuthenticated.getCurrentUser()).thenReturn(userResponse);
        when(redisCacheUtils.get(redisKey, Instant.class)).thenReturn(startTime);
        when(assessmentRepository.findById(assessmentId)).thenReturn(Assessment.builder().assessmentId(assessmentId).title("Test").build());
        when(userRepository.findUserById(userId)).thenReturn(User.builder().userId(userId).firstName("Test").lastName("User").build());

        WorkSessionResponse response = workSessionService.endLogWorkSession(request);

        assertNotNull(response);
        assertNotNull(response.getEndedAt());
        assertEquals("Completed", response.getStatus());
        verify(workSessionRepository).insert(any(WorkSession.class));
        verify(redisCacheUtils).delete(redisKey);
    }

    @Test
    void endLogWorkSession_shouldThrowIfNotFoundInRedis() {
        UserResponse userResponse = UserResponse.builder().userId(userId).build();
        when(userAuthenticated.getCurrentUser()).thenReturn(userResponse);
        when(redisCacheUtils.get(redisKey, Instant.class)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> workSessionService.endLogWorkSession(request));
    }
}
