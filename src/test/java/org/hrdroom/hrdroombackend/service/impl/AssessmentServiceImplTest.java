package org.hrdroom.hrdroombackend.service.impl;

import org.hrdroom.hrdroombackend.mapper.AssessmentMapper;
import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.AssessmentAssign;
import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.request.AssessmentAssignRequest;
import org.hrdroom.hrdroombackend.model.response.AssessmentAssignResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentAssignRepository;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.service.ClassroomService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AssessmentServiceImplTest {

    @Mock
    private AssessmentRepository assessmentRepository;
    @Mock
    private AssessmentAssignRepository assessmentAssignRepository;
    @Mock
    private AssessmentMapper assessmentMapper;
    @Mock
    private UserAuthenticated userAuthenticated;
    @Mock
    private UserMapper userMapper;
    @Mock
    private ClassroomService classroomService;

    @InjectMocks
    private AssessmentServiceImpl assessmentService;

    private UUID assessmentId;
    private UUID classroomId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        assessmentId = UUID.randomUUID();
        classroomId = UUID.randomUUID();
        userId = UUID.randomUUID();
    }

    @Test
    void assignAssessment_shouldUseAssessmentIdFromRequest() {
        // Arrange
        AssessmentAssignRequest request = AssessmentAssignRequest.builder()
                .assessmentId(assessmentId)
                .classroomId(Collections.singletonList(classroomId))
                .build();

        Assessment assessment = Assessment.builder()
                .assessmentId(assessmentId)
                .userId(userId)
                .build();

        User currentUser = User.builder().userId(userId).build();
        UserResponse userResponse = UserResponse.builder().userId(userId).build();

        when(assessmentRepository.findById(assessmentId)).thenReturn(assessment);
        when(userAuthenticated.getCurrentUser()).thenReturn(userResponse);
        when(userMapper.toUser(userResponse)).thenReturn(currentUser);
        when(classroomService.getClassroomById(classroomId)).thenReturn(Classroom.builder().classroomId(classroomId).build());
        when(assessmentAssignRepository.existsByClassroomIdAndAssessmentId(classroomId, assessmentId)).thenReturn(false);
        
        AssessmentAssign savedAssign = AssessmentAssign.builder()
                .assessmentId(assessmentId)
                .classroomId(classroomId)
                .build();
        when(assessmentAssignRepository.insert(any(AssessmentAssign.class))).thenReturn(savedAssign);
        when(assessmentMapper.toAssignResponse(any(AssessmentAssign.class))).thenReturn(new AssessmentAssignResponse());

        // Act
        assessmentService.assignAssessment(request);

        // Assert
        ArgumentCaptor<AssessmentAssign> captor = ArgumentCaptor.forClass(AssessmentAssign.class);
        verify(assessmentAssignRepository).insert(captor.capture());
        
        AssessmentAssign captured = captor.getValue();
        assertEquals(assessmentId, captured.getAssessmentId(), "Assessment ID should match the request assessment ID");
        assertEquals(classroomId, captured.getClassroomId(), "Classroom ID should match the request classroom ID");
    }
}
