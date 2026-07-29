package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.exception.ConflictException;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.mapper.AssessmentMapper;
import org.hrdroom.hrdroombackend.mapper.SubjectMapper;
import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.*;
import org.hrdroom.hrdroombackend.model.enumeration.*;
import org.hrdroom.hrdroombackend.model.enumeration.assessment.AssessmentSortBy;
import org.hrdroom.hrdroombackend.model.request.*;
import org.hrdroom.hrdroombackend.model.response.*;
import org.hrdroom.hrdroombackend.repository.*;
import org.hrdroom.hrdroombackend.service.*;
import org.hrdroom.hrdroombackend.utils.S3Utils;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final AssessmentAssignRepository assessmentAssignRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;
    private final AssessmentResourceRepository assessmentResourceRepository;
    private final SubjectDetailRepository subjectDetailRepository;
    private final AssessmentMapper assessmentMapper;
    private final UserAuthenticated userAuthenticated;
    private final UserMapper userMapper;
    private final SubjectMapper subjectMapper;
    private final S3Utils s3Utils;
    private final ClassroomService classroomService;
    private final CalendarEventService calendarEventService;

    private final SubmissionRepository submissionRepository;
    private final SubmissionResourceRepository submissionResourceRepository;
    private final WorkSessionRepository workSessionRepository;
    private final MeetingRoomService meetingRoomService;
    private final UserProfileService userProfileService;
    private final NotificationService notificationService;

    @Transactional
    @Override
    public AssessmentResponse createAssessment(AssessmentRequest request,List<MultipartFile> files) {
        
        Subject subject = subjectRepository.findById(request.getSubjectId());

        if (subject == null || subject.isDeleted()) {
            throw new ResourceNotFoundException("Subject not found with id: " + request.getSubjectId());
        }
        
        User currentUser = userMapper.toUser(userAuthenticated.getCurrentUser());
        validateTeacherCanUseSubject(currentUser.getUserId(), request.getSubjectId());
        validateTeacherCanUseClassrooms(currentUser.getUserId(), request.getClassroomIds(), request.getSubjectId());

        Assessment assessment = assessmentMapper.toEntity(request);
        assessment.setUserId(currentUser.getUserId());

        if (request.getDueAt() == null || request.getDueAt().isBefore(Instant.now())) {
            throw new BadRequestException("Due date must be after current date");
        }

        if (request.getStartAt() == null || request.getStartAt().isAfter(request.getDueAt())) {
            throw new BadRequestException("Due date must be after start date");
        }

        if (request.getStartAt().isAfter(Instant.now())) {
            assessment.setStatus(AssessmentStatus.SCHEDULED);
        } else {
            assessment.setStatus(AssessmentStatus.IN_PROGRESS);
        }

        assessment.setCreatedTimeZone(currentUser.getTimeZone() == null ? "Asia/Phnom_Penh" : currentUser.getTimeZone());

        Assessment inserted = assessmentRepository.insert(assessment);

        assignAssessment(AssessmentAssignRequest.builder()
                .classroomId(request.getClassroomIds())
                .assessmentId(inserted.getAssessmentId())
                .build());

        if (files != null && !files.isEmpty()) {
           files.forEach(file -> {
               FileMetaData fileMetaData = s3Utils.uploadFile(StorageFolder.ASSESSMENTS, file);

               AssessmentResource resource = AssessmentResource.builder()
                       .fileName(fileMetaData.getFileName())
                       .resourceUrl(fileMetaData.getResourceUrl())
                       .mimeType(fileMetaData.getMimeType())
                       .fileSize(fileMetaData.getFileSize())
                       .resourceType(ResourceType.FILE)
                       .assessmentId(inserted.getAssessmentId())
                       .build();

               assessmentResourceRepository.insert(resource);
           });
        }

        if (request.getResourceLink() != null && !request.getResourceLink().isEmpty()) {
           request.getResourceLink().forEach(link -> {
               AssessmentResource resource = AssessmentResource.builder()
                       .fileName("Resource Link")
                       .resourceUrl(link)
                       .mimeType("text/plain")
                       .fileSize(null)
                       .resourceType(ResourceType.LINK)
                       .assessmentId(inserted.getAssessmentId())
                       .build();
               assessmentResourceRepository.insert(resource);
           });
        }

        MeetingRoomRequest meetingRoom = MeetingRoomRequest.builder()
                                        .title(inserted.getTitle())
                                        .assessmentId(inserted.getAssessmentId())
                                        .build();

        meetingRoomService.createMeetingRoom(meetingRoom);

        CalendarEventRequest calendarEventRequest = CalendarEventRequest.builder()
                .title(inserted.getTitle())
                .description(inserted.getDescription())
                .startAt(inserted.getStartAt())
                .endAt(inserted.getDueAt())
                .assessmentId(inserted.getAssessmentId())
                .build();

        calendarEventService.createEvent(calendarEventRequest);

        AssessmentResponse response = assessmentMapper.toResponse(inserted);
        response.setResources(assessmentResourceRepository.findByAssessmentId(inserted.getAssessmentId()));

        return response;
    }

    @Override
    public AssessmentResponse getAssessmentById(UUID assessmentId) {

        UserResponse currentUser = userAuthenticated.getCurrentUser();

        Assessment assessment = assessmentRepository.findById(assessmentId);

        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }

        if (currentUser.getRole().equals(UserRole.STUDENT.getValue())) {
            User student = userRepository.findUserById(currentUser.getUserId());
            UUID classroomId = student != null ? student.getClassroomId() : null;
            if (classroomId == null || !assessmentAssignRepository.existsByClassroomIdAndAssessmentId(classroomId, assessmentId)) {
                throw new ForbiddenAccessException("You do not have permission to view this assessment");
            }
        } else if (currentUser.getRole().equals(UserRole.TEACHER.getValue()) && !assessment.getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("You do not have permission to view this assessment");
        }

        AssessmentResponse response = assessmentMapper.toResponse(assessment);
        response.setResources(assessmentResourceRepository.findByAssessmentId(assessmentId));

        User assignedBy = userRepository.findUserById(assessment.getUserId());

        AssignedByResponse assignedByResponse = AssignedByResponse.builder()
                .userId(assignedBy.getUserId())
                .fullName(assignedBy.getFullName())
                .build();

        response.setAssignedBy(assignedByResponse);

        List<WorkSession> sessions = workSessionRepository.findByUserIdAndAssessmentId(currentUser.getUserId(), assessmentId);
        
        long totalMinutes = 0;
        long todayMinutes = 0;
        LocalDate today = LocalDate.now();
        Instant now = Instant.now();

        for (WorkSession session : sessions) {
            long duration = sessionDurationMinutes(session, now);
            totalMinutes += duration;

            if (session.getStartedAt() != null && session.getStartedAt().atZone(ZoneId.systemDefault()).toLocalDate().equals(today)) {
                todayMinutes += duration;
            }
        }

        response.setTotalTimeSpentMinutes(totalMinutes);
        response.setTimeSpentTodayMinutes(todayMinutes);
        
        long requiredMinutes = assessment.getRequiredDailyMinutes() != null ? assessment.getRequiredDailyMinutes() : 0;
        response.setRemainingDailyMinutes(Math.max(0, requiredMinutes - todayMinutes));
        
        response.setWorkSessions(sessions.stream().map(session -> WorkSessionResponse.builder()
                .workSessionId(session.getWorkSessionId())
                .startedAt(session.getStartedAt())
                .endedAt(session.getEndedAt())
                .userId(session.getUserId())
                .assessmentId(session.getAssessmentId())
                .durationMinutes(sessionDurationMinutes(session, now))
                .status(session.getEndedAt() == null ? "Active" : "Completed")
                .build()).toList());

        if (currentUser.getRole().equals(UserRole.STUDENT.getValue())) {
            List<Submission> submissions = submissionRepository.findCurrentUserByAssessmentId(currentUser.getUserId(), assessmentId);

            if (!submissions.isEmpty()) {
                response.setCurrentSubmissionStatus(submissions.get(0).getStatus().name());
            } else {
                response.setCurrentSubmissionStatus("ASSIGNED");
            }
        }

        if (!currentUser.getRole().equals(UserRole.STUDENT.getValue())) {
            List<Submission> submissions = submissionRepository.findByAssessmentId(assessmentId);

            List<SubmissionResponse> submissionResponses = submissions.stream().map(submission -> SubmissionResponse.builder()
                    .submissionId(submission.getSubmissionId())
                    .status(submission.getStatus())
                    .submittedAt(submission.getSubmittedAt())
                    .studentName(submission.getUser().getFullName())
                    .assessmentTitle(submission.getAssessment().getTitle())
                    .isResubmission(submission.getIsResubmission())
                    .submissionResources(submissionResourceRepository.findAllBySubmissionId(submission.getSubmissionId()).stream().map(submissionResource -> {
                        submissionResource
                                .setResourceType(!Objects.equals(submissionResource.getMimeType(), ResourceType.LINK.name()) ? ResourceType.FILE : ResourceType.LINK);
                        return submissionResource;
                    }).toList())
                    .build()).toList();

            response.setStudentWorks(submissionResponses);
        }

        if(assessment.getStatus() != AssessmentStatus.SCHEDULED){
            MeetingRoom meetingRoom = meetingRoomService.getMeetingRoomByAssessmentId(assessmentId);
            if (meetingRoom != null) {
                response.setMeetingId(meetingRoom.getMeetingRoomId());
            }
        }

        return response;
    }

    @Override
    public List<AssessmentResponse> getMyAssessments() {
        UserResponse currentUser = userProfileService.getCurrentUserProfile();


        List<Assessment> assessments = List.of();
        if (currentUser.getRole().equals(UserRole.TEACHER.getValue())) {
            assessments = assessmentRepository.findByUserId(currentUser.getUserId());
        } else {
            if(currentUser.getClassroom().getClassroomId() != null){
        assessments = assessmentRepository.findByClassroomId(currentUser.getClassroom().getClassroomId());
            }

            assessments = assessments.stream().filter(assessment
                    -> assessment.getStatus() == AssessmentStatus.IN_PROGRESS).toList();
        }

        return assessments.stream().map(assessment -> {
            AssessmentResponse response = assessmentMapper.toResponse(assessment);

            User assignedBy = userRepository.findUserById(assessment.getUserId());
            if (assignedBy != null) {
                AssignedByResponse assignedByResponse = AssignedByResponse.builder()
                        .userId(assignedBy.getUserId())
                        .fullName(assignedBy.getFullName())
                        .build();
                response.setAssignedBy(assignedByResponse);
            }

            response.setResources(assessmentResourceRepository.findByAssessmentId(assessment.getAssessmentId()));

            if (currentUser.getRole().equals(UserRole.STUDENT.getValue())) {
                List<Submission> submissions = submissionRepository.findCurrentUserByAssessmentId(currentUser.getUserId(), assessment.getAssessmentId());
                if (!submissions.isEmpty()) {
                    response.setCurrentSubmissionStatus(submissions.get(0).getStatus().name());
                } else {
                    response.setCurrentSubmissionStatus("ASSIGNED");
                }

                if(assessment.getStatus() != AssessmentStatus.SCHEDULED){
                    MeetingRoom meetingRoom = meetingRoomService.getMeetingRoomByAssessmentId(assessment.getAssessmentId());
                    if (meetingRoom != null) {
                        response.setMeetingId(meetingRoom.getMeetingRoomId());
                    }
                }
            }

            return response;
        }).toList();
    }
    @Transactional
    @Override
    public AssessmentResponse updateAssessment(UUID assessmentId, AssessmentRequest request, List<MultipartFile> files) {
        Assessment existingAssessment = assessmentRepository.findById(assessmentId);

        if (existingAssessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }

        User currentUser = userMapper.toUser(userAuthenticated.getCurrentUser());

        if (!existingAssessment.getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("You do not have permission to update this assessment");
        }

        if (request.getDueAt() == null || request.getDueAt().isBefore(Instant.now())) {
            throw new BadRequestException("Due date must be after current date");
        }

        if (request.getStartAt() == null || request.getStartAt().isAfter(request.getDueAt())) {
            throw new BadRequestException("Due date must be after start date");
        }

        Subject subject = subjectRepository.findById(request.getSubjectId());
        if (subject == null || subject.isDeleted()) {
            throw new ResourceNotFoundException("Subject not found with id: " + request.getSubjectId());
        }
        validateTeacherCanUseSubject(currentUser.getUserId(), request.getSubjectId());
        if (request.getClassroomIds() != null && !request.getClassroomIds().isEmpty()) {
            validateTeacherCanUseClassrooms(currentUser.getUserId(), request.getClassroomIds(), request.getSubjectId());
        }

        Assessment updateData = assessmentMapper.toEntity(request);
        updateData.setAssessmentId(assessmentId);
        updateData.setUserId(existingAssessment.getUserId());
        updateData.setStatus(existingAssessment.getStatus());
        updateData.setCreatedTimeZone(existingAssessment.getCreatedTimeZone());

        assessmentRepository.update(updateData);

        if (files != null && !files.isEmpty()) {
            files.forEach(file -> {
                FileMetaData fileMetaData = s3Utils.uploadFile(StorageFolder.ASSESSMENTS, file);
                AssessmentResource resource = AssessmentResource.builder()
                        .fileName(fileMetaData.getFileName())
                        .resourceUrl(fileMetaData.getResourceUrl())
                        .mimeType(fileMetaData.getMimeType())
                        .fileSize(fileMetaData.getFileSize())
                        .resourceType(ResourceType.FILE)
                        .assessmentId(assessmentId)
                        .build();
                assessmentResourceRepository.insert(resource);
            });
        }

        if (request.getResourceLink() != null && !request.getResourceLink().isEmpty()) {
             request.getResourceLink().forEach(link -> {
                 AssessmentResource resource = AssessmentResource.builder()
                         .fileName("Resource Link")
                         .resourceUrl(link)
                         .mimeType("text/plain")
                         .fileSize(null)
                         .resourceType(ResourceType.LINK)
                         .assessmentId(assessmentId)
                         .build();
                 assessmentResourceRepository.insert(resource);
             });
        }
        
        AssessmentResponse response = assessmentMapper.toResponse(updateData);
        response.setSubject(subjectMapper.toResponse(subject));
        response.setResources(assessmentResourceRepository.findByAssessmentId(assessmentId));

        User assignedBy = userRepository.findUserById(existingAssessment.getUserId());

        AssignedByResponse assignedByResponse = AssignedByResponse.builder()
                .userId(assignedBy.getUserId())
                .fullName(assignedBy.getFullName())
                .build();

        response.setAssignedBy(assignedByResponse);


        CalendarEventResponse calendarEvent = calendarEventService.getEventByAssessmentId(assessmentId);

        if(calendarEvent == null){
            throw new ResourceNotFoundException("Calendar event not found with assessment id: " + assessmentId);
        }

        CalendarEventRequest calendarEventRequest = CalendarEventRequest.builder()
                .title(response.getTitle())
                .description(response.getDescription())
                .startAt(response.getStartAt()).endAt(response.getDueAt())
                .assessmentId(response.getAssessmentId())
                .build();

        calendarEventService.updateEvent(calendarEvent.getCalendarEventId(), calendarEventRequest);

        return response;
    }

    @Override
    public void deleteAssessment(UUID assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId);
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }

        User currentUser = userMapper.toUser(userAuthenticated.getCurrentUser());
        if (!assessment.getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("You do not have permission to delete this assessment");
        }

        meetingRoomService.updateMeetingRoomByAssessmentId(assessmentId, MeetingRoomStatus.CLOSED);
        CalendarEventResponse calendarEvent = calendarEventService.getEventByAssessmentId(assessmentId);

        if(calendarEvent == null){
            throw new ResourceNotFoundException("Calendar event not found with id: " + assessmentId);
        }

        calendarEventService.deleteEvent(calendarEvent.getCalendarEventId());
        assessmentRepository.softDelete(assessmentId);
    }

    @Override
    public List<AssessmentAssignResponse> assignAssessment(AssessmentAssignRequest request) {
        Assessment assessment = assessmentRepository.findById(request.getAssessmentId());
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + request.getAssessmentId());
        }

        User currentUser = userMapper.toUser(userAuthenticated.getCurrentUser());
        if (!assessment.getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("You do not have permission to assign this assessment");
        }

        validateTeacherCanUseSubject(currentUser.getUserId(), assessment.getSubjectId());
        validateTeacherCanUseClassrooms(currentUser.getUserId(), request.getClassroomId(), assessment.getSubjectId());

        request.getClassroomId().stream().forEach(classroomId -> {
            if (assessmentAssignRepository.existsByClassroomIdAndAssessmentId(classroomId, request.getAssessmentId())) {
                throw new ConflictException("Assessment is already assigned to this classroom");
            }
        });

        List<AssessmentAssignResponse> assessmentAssignResponses = new ArrayList<>();

        request.getClassroomId().stream().forEach(classroomId -> {
            AssessmentAssign assessmentAssign = AssessmentAssign.builder()
                    .classroomId(classroomId)
                    .assessmentId(request.getAssessmentId())
                    .build();

            assessmentAssignResponses.add(assessmentMapper.toAssignResponse(assessmentAssignRepository.insert(assessmentAssign)));
            
            // Notify students in the classroom
            List<User> students = userRepository.findStudentsByClassroomId(classroomId);
            if (!students.isEmpty()) {
                List<UUID> studentIds = students.stream().map(User::getUserId).toList();
                notificationService.createNotification(NotificationRequest.builder()
                        .title("New Assessment Assigned")
                        .content("A new assessment \"" + assessment.getTitle() + "\" has been assigned to your classroom.")
                        .type(NotificationType.ASSESSMENT_ASSIGNED)
                        .sendToUserIds(studentIds)
                        .build());
            }
        });

        return assessmentAssignResponses;
    }

    @Override
    public void unassignAssessment(UUID assessmentAssignId) {
        AssessmentAssign assignment = assessmentAssignRepository.findById(assessmentAssignId);
        if (assignment == null) {
            throw new ResourceNotFoundException("Assignment not found with id: " + assessmentAssignId);
        }

        Assessment assessment = assessmentRepository.findById(assignment.getAssessmentId());
        User currentUser = userMapper.toUser(userAuthenticated.getCurrentUser());
        if (assessment != null && !assessment.getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("You do not have permission to unassign this assessment");
        }

        assessmentAssignRepository.delete(assessmentAssignId);
    }

    @Override
    public List<AssessmentAssignResponse> getAssignmentsByAssessmentId(UUID assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId);
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }
        
        List<AssessmentAssign> assignments = assessmentAssignRepository.findByAssessmentId(assessmentId);
        return assessmentMapper.toAssignResponseList(assignments);
    }

    @Override
    public List<AssessmentAssignResponse> getAssignmentsByClassroomId(UUID classroomId) {
        List<AssessmentAssign> assignments = assessmentAssignRepository.findByClassroomId(classroomId);
        return assessmentMapper.toAssignResponseList(assignments);
    }

    private long sessionDurationMinutes(WorkSession session, Instant fallbackEnd) {
        if (session.getStartedAt() == null) {
            return 0;
        }
        Instant endedAt = session.getEndedAt() != null ? session.getEndedAt() : fallbackEnd;
        return Math.max(0, Duration.between(session.getStartedAt(), endedAt).toMinutes());
    }

    @Override
    public List<AssessmentResponse> getAllAssessments(Integer page, Integer size, AssessmentSortBy sortBy, 
                                                      AssessmentStatus status, AssessmentType type, UUID subjectId) {

        if(page < 1) page = 1;
        if(size < 1) size = 10;
        if(sortBy == null) sortBy = AssessmentSortBy.CREATED_DATE;

        String statusStr = status != null ? status.name() : null;
        String typeStr = type != null ? type.name() : null;

        List<Assessment> assessments = assessmentRepository.findAll((page - 1) * size, size, sortBy.getValue(), statusStr, typeStr, subjectId);
        return assessmentMapper.toResponseList(assessments);
    }

    private void validateTeacherCanUseSubject(UUID teacherId, UUID subjectId) {
        if (!subjectDetailRepository.existsAssignment(subjectId, teacherId)) {
            throw new ForbiddenAccessException("You can only create assessments for your assigned subjects");
        }
    }

    private void validateTeacherCanUseClassrooms(UUID teacherId, List<UUID> classroomIds, UUID subjectId) {
        if (classroomIds == null || classroomIds.isEmpty()) {
            throw new BadRequestException("classroomIds is required");
        }
        if (classroomIds.stream().anyMatch(Objects::isNull)) {
            throw new BadRequestException("classroomIds must not contain null values");
        }

        Set<UUID> uniqueClassroomIds = new LinkedHashSet<>(classroomIds);
        for (UUID classroomId : uniqueClassroomIds) {
            Classroom classroom = classroomService.getClassroomById(classroomId);
            if (classroom == null) {
                throw new ResourceNotFoundException("Classroom not found with id : " +  classroomId);
            }
            if (!isTeacherAssignedToClassroom(teacherId, classroom)) {
                throw new ForbiddenAccessException("You can only assign assessments to your own classrooms");
            }
            if (!isSubjectAssignedToClassroom(subjectId, classroom)) {
                throw new ForbiddenAccessException("You can only assign assessments to classrooms that include the selected subject");
            }
        }
    }

    private boolean isTeacherAssignedToClassroom(UUID teacherId, Classroom classroom) {
        if (classroom.getTeacherIds() != null && !classroom.getTeacherIds().isEmpty()) {
            return classroom.getTeacherIds().contains(teacherId);
        }
        return classroomService.getTaughtClassrooms().stream()
                .map(ClassroomProfileResponse::getClassroomId)
                .filter(Objects::nonNull)
                .anyMatch(classroomId -> Objects.equals(classroomId, classroom.getClassroomId()));
    }

    private boolean isSubjectAssignedToClassroom(UUID subjectId, Classroom classroom) {
        return classroom.getSubjectIds() == null
                || classroom.getSubjectIds().isEmpty()
                || classroom.getSubjectIds().contains(subjectId);
    }
}
