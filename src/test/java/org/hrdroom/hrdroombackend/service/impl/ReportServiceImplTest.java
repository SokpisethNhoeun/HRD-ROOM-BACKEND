package org.hrdroom.hrdroombackend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.hrdroom.hrdroombackend.client.ClassroomClient;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.AssessmentAssign;
import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.entity.Report;
import org.hrdroom.hrdroombackend.model.enumeration.ReportType;
import org.hrdroom.hrdroombackend.model.request.ClassBasedReportRequest;
import org.hrdroom.hrdroombackend.model.request.TaskBasedReportRequest;
import org.hrdroom.hrdroombackend.model.response.ReportCreateResponse;
import org.hrdroom.hrdroombackend.model.response.ReportDetailResponse;
import org.hrdroom.hrdroombackend.model.response.SubjectResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentAssignRepository;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.ReportRepository;
import org.hrdroom.hrdroombackend.repository.SubjectDetailRepository;
import org.hrdroom.hrdroombackend.repository.SubmissionRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.service.ClassroomService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private AssessmentAssignRepository assessmentAssignRepository;

    @Mock
    private ClassroomClient classroomClient;

    @Mock
    private ClassroomService classroomService;

    @Mock
    private SubjectDetailRepository subjectDetailRepository;

    @Mock
    private UserAuthenticated userAuthenticated;

    @Mock
    private UserRepository userRepository;

    private ReportServiceImpl reportService;

    @BeforeEach
    void setUp() {
        reportService = new ReportServiceImpl(
                reportRepository,
                submissionRepository,
                assessmentRepository,
                assessmentAssignRepository,
                classroomClient,
                classroomService,
                subjectDetailRepository,
                userAuthenticated,
                userRepository,
                new ObjectMapper()
        );
    }

    @Test
    void generateTaskBasedReportUsesAssignedClassrooms() {
        UUID userId = UUID.randomUUID();
        UUID assessmentId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        UUID classA = UUID.randomUUID();
        UUID classB = UUID.randomUUID();
        UUID reportId = UUID.randomUUID();

        when(userAuthenticated.getCurrentUser()).thenReturn(UserResponse.builder().userId(userId).build());
        when(assessmentRepository.findById(assessmentId)).thenReturn(Assessment.builder()
                .assessmentId(assessmentId)
                .userId(userId)
                .subjectId(subjectId)
                .build());
        when(assessmentAssignRepository.findByAssessmentId(assessmentId)).thenReturn(List.of(
                AssessmentAssign.builder().assessmentId(assessmentId).classroomId(classA).build(),
                AssessmentAssign.builder().assessmentId(assessmentId).classroomId(classB).build(),
                AssessmentAssign.builder().assessmentId(assessmentId).classroomId(classA).build()
        ));
        when(classroomService.getClassroomById(classA)).thenReturn(Classroom.builder().classroomId(classA).build());
        when(classroomService.getClassroomById(classB)).thenReturn(Classroom.builder().classroomId(classB).build());
        when(userRepository.findStudentsByClassroomId(classA)).thenReturn(List.of());
        when(userRepository.findStudentsByClassroomId(classB)).thenReturn(List.of());
        when(submissionRepository.findScoresByAssessmentId(assessmentId)).thenReturn(List.of());
        when(reportRepository.insert(any(Report.class))).thenAnswer(invocation -> {
            Report report = invocation.getArgument(0);
            report.setReportId(reportId);
            return report;
        });

        ReportCreateResponse response = reportService.generateTaskBasedReport(TaskBasedReportRequest.builder()
                .title("Task report")
                .assessmentId(assessmentId)
                .startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 6, 30))
                .build());

        assertThat(response.getReportId()).isEqualTo(reportId);
        verify(reportRepository).insertClassroomLink(reportId, classA);
        verify(reportRepository).insertClassroomLink(reportId, classB);
    }

    @Test
    void generateTaskBasedReportFailsWhenAssessmentHasNoAssignedClassrooms() {
        UUID userId = UUID.randomUUID();
        UUID assessmentId = UUID.randomUUID();

        when(userAuthenticated.getCurrentUser()).thenReturn(UserResponse.builder().userId(userId).build());
        when(assessmentRepository.findById(assessmentId)).thenReturn(Assessment.builder()
                .assessmentId(assessmentId)
                .userId(userId)
                .subjectId(UUID.randomUUID())
                .build());
        when(assessmentAssignRepository.findByAssessmentId(assessmentId)).thenReturn(List.of());

        assertThatThrownBy(() -> reportService.generateTaskBasedReport(TaskBasedReportRequest.builder()
                .title("Task report")
                .assessmentId(assessmentId)
                .startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 6, 30))
                .build()))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Assessment has no assigned classrooms");

        verify(reportRepository, never()).insert(any(Report.class));
    }

    @Test
    void generateTaskBasedReportFailsForAssessmentOwnedByAnotherTeacher() {
        UUID assessmentId = UUID.randomUUID();

        when(userAuthenticated.getCurrentUser()).thenReturn(UserResponse.builder().userId(UUID.randomUUID()).build());
        when(assessmentRepository.findById(assessmentId)).thenReturn(Assessment.builder()
                .assessmentId(assessmentId)
                .userId(UUID.randomUUID())
                .subjectId(UUID.randomUUID())
                .build());

        assertThatThrownBy(() -> reportService.generateTaskBasedReport(TaskBasedReportRequest.builder()
                .title("Task report")
                .assessmentId(assessmentId)
                .startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 6, 30))
                .build()))
                .isInstanceOf(ForbiddenAccessException.class)
                .hasMessage("You do not have permission to generate a report for this assessment");

        verify(assessmentAssignRepository, never()).findByAssessmentId(assessmentId);
        verify(reportRepository, never()).insert(any(Report.class));
    }

    @Test
    void generateClassBasedReportAutoSelectsOnlySubject() {
        UUID teacherId = UUID.randomUUID();
        UUID otherTeacherId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID ownedSubjectId = UUID.randomUUID();
        UUID otherSubjectId = UUID.randomUUID();
        UUID ownedSubjectAssessmentId = UUID.randomUUID();
        UUID otherSubjectAssessmentId = UUID.randomUUID();
        UUID reportId = UUID.randomUUID();

        when(userAuthenticated.getCurrentUser()).thenReturn(UserResponse.builder().userId(teacherId).build());
        when(classroomService.getClassroomById(classId)).thenReturn(Classroom.builder().classroomId(classId).build());
        when(subjectDetailRepository.findSubjectsByTeacherId(teacherId)).thenReturn(List.of(
                SubjectResponse.builder().subjectId(ownedSubjectId).build()
        ));
        when(assessmentAssignRepository.findByClassroomId(classId)).thenReturn(List.of(
                AssessmentAssign.builder().assessmentId(ownedSubjectAssessmentId).classroomId(classId).build(),
                AssessmentAssign.builder().assessmentId(otherSubjectAssessmentId).classroomId(classId).build()
        ));
        when(assessmentRepository.findById(ownedSubjectAssessmentId)).thenReturn(Assessment.builder()
                .assessmentId(ownedSubjectAssessmentId)
                .userId(otherTeacherId)
                .subjectId(ownedSubjectId)
                .startAt(Instant.parse("2026-06-05T00:00:00Z"))
                .dueAt(Instant.parse("2026-06-10T00:00:00Z"))
                .build());
        when(assessmentRepository.findById(otherSubjectAssessmentId)).thenReturn(Assessment.builder()
                .assessmentId(otherSubjectAssessmentId)
                .userId(otherTeacherId)
                .subjectId(otherSubjectId)
                .startAt(Instant.parse("2026-06-05T00:00:00Z"))
                .dueAt(Instant.parse("2026-06-10T00:00:00Z"))
                .build());
        when(userRepository.findStudentsByClassroomId(classId)).thenReturn(List.of());
        when(submissionRepository.findScoresByAssessmentIdInRange(eq(ownedSubjectAssessmentId), any(Instant.class), any(Instant.class)))
                .thenReturn(List.of());
        when(reportRepository.insert(any(Report.class))).thenAnswer(invocation -> {
            Report report = invocation.getArgument(0);
            report.setReportId(reportId);
            return report;
        });

        reportService.generateClassBasedReport(ClassBasedReportRequest.builder()
                .title("Class report")
                .classroomIds(List.of(classId))
                .startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 6, 30))
                .build());

        verify(submissionRepository).findScoresByAssessmentIdInRange(eq(ownedSubjectAssessmentId), any(Instant.class), any(Instant.class));
        verify(submissionRepository, never()).findScoresByAssessmentIdInRange(eq(otherSubjectAssessmentId), any(Instant.class), any(Instant.class));
    }

    @Test
    void generateClassBasedReportUsesSelectedSubjectsWhenTeacherHasMultipleSubjects() {
        UUID teacherId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID selectedSubjectId = UUID.randomUUID();
        UUID unselectedSubjectId = UUID.randomUUID();
        UUID selectedAssessmentId = UUID.randomUUID();
        UUID unselectedAssessmentId = UUID.randomUUID();
        UUID reportId = UUID.randomUUID();

        when(userAuthenticated.getCurrentUser()).thenReturn(UserResponse.builder().userId(teacherId).build());
        when(classroomService.getClassroomById(classId)).thenReturn(Classroom.builder().classroomId(classId).build());
        when(subjectDetailRepository.findSubjectsByTeacherId(teacherId)).thenReturn(List.of(
                SubjectResponse.builder().subjectId(selectedSubjectId).build(),
                SubjectResponse.builder().subjectId(unselectedSubjectId).build()
        ));
        when(assessmentAssignRepository.findByClassroomId(classId)).thenReturn(List.of(
                AssessmentAssign.builder().assessmentId(selectedAssessmentId).classroomId(classId).build(),
                AssessmentAssign.builder().assessmentId(unselectedAssessmentId).classroomId(classId).build()
        ));
        when(assessmentRepository.findById(selectedAssessmentId)).thenReturn(Assessment.builder()
                .assessmentId(selectedAssessmentId)
                .subjectId(selectedSubjectId)
                .startAt(Instant.parse("2026-06-05T00:00:00Z"))
                .dueAt(Instant.parse("2026-06-10T00:00:00Z"))
                .build());
        when(assessmentRepository.findById(unselectedAssessmentId)).thenReturn(Assessment.builder()
                .assessmentId(unselectedAssessmentId)
                .subjectId(unselectedSubjectId)
                .startAt(Instant.parse("2026-06-05T00:00:00Z"))
                .dueAt(Instant.parse("2026-06-10T00:00:00Z"))
                .build());
        when(userRepository.findStudentsByClassroomId(classId)).thenReturn(List.of());
        when(submissionRepository.findScoresByAssessmentIdInRange(eq(selectedAssessmentId), any(Instant.class), any(Instant.class)))
                .thenReturn(List.of());
        when(reportRepository.insert(any(Report.class))).thenAnswer(invocation -> {
            Report report = invocation.getArgument(0);
            report.setReportId(reportId);
            return report;
        });

        reportService.generateClassBasedReport(ClassBasedReportRequest.builder()
                .title("Class report")
                .classroomIds(List.of(classId))
                .subjectIds(List.of(selectedSubjectId))
                .startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 6, 30))
                .build());

        verify(submissionRepository).findScoresByAssessmentIdInRange(eq(selectedAssessmentId), any(Instant.class), any(Instant.class));
        verify(submissionRepository, never()).findScoresByAssessmentIdInRange(eq(unselectedAssessmentId), any(Instant.class), any(Instant.class));
    }

    @Test
    void generateClassBasedReportRequiresSubjectSelectionWhenTeacherHasMultipleSubjects() {
        UUID teacherId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();

        when(userAuthenticated.getCurrentUser()).thenReturn(UserResponse.builder().userId(teacherId).build());
        when(classroomService.getClassroomById(classId)).thenReturn(Classroom.builder().classroomId(classId).build());
        when(subjectDetailRepository.findSubjectsByTeacherId(teacherId)).thenReturn(List.of(
                SubjectResponse.builder().subjectId(UUID.randomUUID()).build(),
                SubjectResponse.builder().subjectId(UUID.randomUUID()).build()
        ));

        assertThatThrownBy(() -> reportService.generateClassBasedReport(ClassBasedReportRequest.builder()
                .title("Class report")
                .classroomIds(List.of(classId))
                .startDate(LocalDate.of(2026, 6, 1))
                .endDate(LocalDate.of(2026, 6, 30))
                .build()))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("subjectIds is required when teacher has multiple subjects");

        verify(reportRepository, never()).insert(any(Report.class));
    }

    @Test
    void getReportMetaIncludesSelectedSubjectIdsWithoutReportData() {
        UUID userId = UUID.randomUUID();
        UUID reportId = UUID.randomUUID();
        UUID subjectA = UUID.randomUUID();
        UUID subjectB = UUID.randomUUID();

        when(userAuthenticated.getCurrentUser()).thenReturn(UserResponse.builder().userId(userId).build());
        when(reportRepository.findById(reportId)).thenReturn(Report.builder()
                .reportId(reportId)
                .title("Class report")
                .reportType(ReportType.CLASS)
                .userId(userId)
                .startDate(Instant.parse("2026-06-01T00:00:00Z"))
                .endDate(Instant.parse("2026-06-30T16:59:59Z"))
                .generatedAt(Instant.parse("2026-06-01T05:00:00Z"))
                .reportData("""
                        {"selectedSubjectIds":["%s","%s"]}
                        """.formatted(subjectA, subjectB))
                .build());

        ReportDetailResponse response = reportService.getReportMeta(reportId);

        assertThat(response.getSelectedSubjectIds()).containsExactly(subjectA, subjectB);
        assertThat(response.getReportData()).isNull();
    }
}
