package org.hrdroom.hrdroombackend.service.impl;

import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.mapper.AssessmentMapper;
import org.hrdroom.hrdroombackend.mapper.SubjectMapper;
import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.AssessmentAssign;
import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.entity.Subject;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.request.AssessmentAssignRequest;
import org.hrdroom.hrdroombackend.model.request.AssessmentRequest;
import org.hrdroom.hrdroombackend.model.response.AssessmentAssignResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentAssignRepository;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.AssessmentResourceRepository;
import org.hrdroom.hrdroombackend.repository.SubjectDetailRepository;
import org.hrdroom.hrdroombackend.repository.SubjectRepository;
import org.hrdroom.hrdroombackend.repository.SubmissionRepository;
import org.hrdroom.hrdroombackend.repository.SubmissionResourceRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.repository.WorkSessionRepository;
import org.hrdroom.hrdroombackend.service.CalendarEventService;
import org.hrdroom.hrdroombackend.service.ClassroomService;
import org.hrdroom.hrdroombackend.service.MeetingRoomService;
import org.hrdroom.hrdroombackend.service.NotificationService;
import org.hrdroom.hrdroombackend.service.UserProfileService;
import org.hrdroom.hrdroombackend.utils.S3Utils;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssessmentServiceImplTest {

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private AssessmentAssignRepository assessmentAssignRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AssessmentResourceRepository assessmentResourceRepository;

    @Mock
    private SubjectDetailRepository subjectDetailRepository;

    @Mock
    private AssessmentMapper assessmentMapper;

    @Mock
    private UserAuthenticated userAuthenticated;

    @Mock
    private UserMapper userMapper;

    @Mock
    private SubjectMapper subjectMapper;

    @Mock
    private S3Utils s3Utils;

    @Mock
    private ClassroomService classroomService;

    @Mock
    private CalendarEventService calendarEventService;

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private SubmissionResourceRepository submissionResourceRepository;

    @Mock
    private WorkSessionRepository workSessionRepository;

    @Mock
    private MeetingRoomService meetingRoomService;

    @Mock
    private UserProfileService userProfileService;

    @Mock
    private NotificationService notificationService;

    private AssessmentServiceImpl assessmentService;

    @BeforeEach
    void setUp() {
        assessmentService = new AssessmentServiceImpl(
                assessmentRepository,
                assessmentAssignRepository,
                subjectRepository,
                userRepository,
                assessmentResourceRepository,
                subjectDetailRepository,
                assessmentMapper,
                userAuthenticated,
                userMapper,
                subjectMapper,
                s3Utils,
                classroomService,
                calendarEventService,
                submissionRepository,
                submissionResourceRepository,
                workSessionRepository,
                meetingRoomService,
                userProfileService,
                notificationService
        );
    }

    @Test
    void createAssessmentRejectsSubjectNotAssignedToTeacher() {
        UUID teacherId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();

        mockCurrentTeacher(teacherId);
        when(subjectRepository.findById(subjectId)).thenReturn(Subject.builder()
                .subjectId(subjectId)
                .build());
        when(subjectDetailRepository.existsAssignment(subjectId, teacherId)).thenReturn(false);

        assertThatThrownBy(() -> assessmentService.createAssessment(assessmentRequest(subjectId, List.of(UUID.randomUUID())), List.of()))
                .isInstanceOf(ForbiddenAccessException.class)
                .hasMessage("You can only create assessments for your assigned subjects");

        verify(assessmentRepository, never()).insert(any(Assessment.class));
        verify(classroomService, never()).getClassroomById(any(UUID.class));
    }

    @Test
    void createAssessmentRejectsClassroomNotAssignedToTeacher() {
        UUID teacherId = UUID.randomUUID();
        UUID otherTeacherId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        UUID classroomId = UUID.randomUUID();

        mockCurrentTeacher(teacherId);
        when(subjectRepository.findById(subjectId)).thenReturn(Subject.builder()
                .subjectId(subjectId)
                .build());
        when(subjectDetailRepository.existsAssignment(subjectId, teacherId)).thenReturn(true);
        when(classroomService.getClassroomById(classroomId)).thenReturn(Classroom.builder()
                .classroomId(classroomId)
                .teacherIds(List.of(otherTeacherId))
                .subjectIds(List.of(subjectId))
                .build());

        assertThatThrownBy(() -> assessmentService.createAssessment(assessmentRequest(subjectId, List.of(classroomId)), List.of()))
                .isInstanceOf(ForbiddenAccessException.class)
                .hasMessage("You can only assign assessments to your own classrooms");

        verify(assessmentRepository, never()).insert(any(Assessment.class));
    }

    @Test
    void assignAssessmentRejectsClassroomNotAssignedToTeacher() {
        UUID teacherId = UUID.randomUUID();
        UUID otherTeacherId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        UUID assessmentId = UUID.randomUUID();
        UUID classroomId = UUID.randomUUID();

        mockCurrentTeacher(teacherId);
        when(assessmentRepository.findById(assessmentId)).thenReturn(Assessment.builder()
                .assessmentId(assessmentId)
                .userId(teacherId)
                .subjectId(subjectId)
                .build());
        when(subjectDetailRepository.existsAssignment(subjectId, teacherId)).thenReturn(true);
        when(classroomService.getClassroomById(classroomId)).thenReturn(Classroom.builder()
                .classroomId(classroomId)
                .teacherIds(List.of(otherTeacherId))
                .subjectIds(List.of(subjectId))
                .build());

        assertThatThrownBy(() -> assessmentService.assignAssessment(AssessmentAssignRequest.builder()
                .assessmentId(assessmentId)
                .classroomId(List.of(classroomId))
                .build()))
                .isInstanceOf(ForbiddenAccessException.class)
                .hasMessage("You can only assign assessments to your own classrooms");

        verify(assessmentAssignRepository, never()).insert(any(AssessmentAssign.class));
    }

    @Test
    void assignAssessmentAllowsOwnedSubjectAndClassroom() {
        UUID teacherId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        UUID assessmentId = UUID.randomUUID();
        UUID classroomId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();

        mockCurrentTeacher(teacherId);
        when(assessmentRepository.findById(assessmentId)).thenReturn(Assessment.builder()
                .assessmentId(assessmentId)
                .userId(teacherId)
                .subjectId(subjectId)
                .build());
        when(subjectDetailRepository.existsAssignment(subjectId, teacherId)).thenReturn(true);
        when(classroomService.getClassroomById(classroomId)).thenReturn(Classroom.builder()
                .classroomId(classroomId)
                .teacherIds(List.of(teacherId))
                .subjectIds(List.of(subjectId))
                .build());
        when(assessmentAssignRepository.existsByClassroomIdAndAssessmentId(classroomId, assessmentId)).thenReturn(false);
        when(assessmentAssignRepository.insert(any(AssessmentAssign.class))).thenAnswer(invocation -> {
            AssessmentAssign assignment = invocation.getArgument(0);
            assignment.setAssessmentAssignId(assignmentId);
            return assignment;
        });
        when(assessmentMapper.toAssignResponse(any(AssessmentAssign.class))).thenReturn(AssessmentAssignResponse.builder()
                .assessmentAssignId(assignmentId)
                .assessmentId(assessmentId)
                .classroomId(classroomId)
                .build());
        when(userRepository.findStudentsByClassroomId(classroomId)).thenReturn(List.of());

        List<AssessmentAssignResponse> response = assessmentService.assignAssessment(AssessmentAssignRequest.builder()
                .assessmentId(assessmentId)
                .classroomId(List.of(classroomId))
                .build());

        assertThat(response).hasSize(1);
        assertThat(response.get(0).getAssessmentAssignId()).isEqualTo(assignmentId);
        verify(assessmentAssignRepository).insert(any(AssessmentAssign.class));
    }

    private void mockCurrentTeacher(UUID teacherId) {
        UserResponse currentUser = UserResponse.builder()
                .userId(teacherId)
                .build();
        when(userAuthenticated.getCurrentUser()).thenReturn(currentUser);
        when(userMapper.toUser(currentUser)).thenReturn(User.builder()
                .userId(teacherId)
                .timeZone("Asia/Phnom_Penh")
                .build());
    }

    private AssessmentRequest assessmentRequest(UUID subjectId, List<UUID> classroomIds) {
        return AssessmentRequest.builder()
                .title("Algorithms homework")
                .subjectId(subjectId)
                .classroomIds(classroomIds)
                .startAt(Instant.now())
                .dueAt(Instant.now().plusSeconds(3600))
                .build();
    }
}
