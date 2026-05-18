package org.hrdroom.hrdroombackend.service.impl;

import org.hrdroom.hrdroombackend.mapper.SubjectMapper;
import org.hrdroom.hrdroombackend.mapper.SubmissionMapper;
import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.*;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.ConflictException;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.mapper.AssessmentMapper;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentStatus;
import org.hrdroom.hrdroombackend.model.enumeration.ResourceType;
import org.hrdroom.hrdroombackend.model.enumeration.UserRole;
import org.hrdroom.hrdroombackend.model.enumeration.assessment.AssessmentSortBy;
import org.hrdroom.hrdroombackend.model.request.AssessmentAssignRequest;
import org.hrdroom.hrdroombackend.model.request.AssessmentRequest;
import org.hrdroom.hrdroombackend.model.response.*;
import org.hrdroom.hrdroombackend.repository.*;
import org.hrdroom.hrdroombackend.service.AssessmentService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final AssessmentAssignRepository assessmentAssignRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;
    private final AssessmentMapper assessmentMapper;
    private final UserAuthenticated userAuthenticated;
    private final UserMapper userMapper;
    private final SubjectMapper subjectMapper;

    private final UUID MOCKUP_CLASSROOM_ID = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");
    private final SubmissionMapper submissionMapper;
    private final SubmissionRepository submissionRepository;
    private final SubmissionResourceRepository submissionResourceRepository;

    @Override
    public AssessmentResponse createAssessment(AssessmentRequest request) {
        
        Subject subject = subjectRepository.findById(request.getSubjectId());

        if (subject == null || subject.isDeleted()) {
            throw new ResourceNotFoundException("Subject not found with id: " + request.getSubjectId());
        }
        
        User currentUser = userMapper.toUser(userAuthenticated.getCurrentUser());
        Assessment assessment = assessmentMapper.toEntity(request);
        assessment.setUserId(currentUser.getUserId());
        assessment.setStatus(AssessmentStatus.IN_PROGRESS);
        assessment.setCreatedTimeZone(currentUser.getTimeZone() == null ? "Asia/Phnom_Penh" : currentUser.getTimeZone());

        Assessment inserted = assessmentRepository.insert(assessment);
        return assessmentMapper.toResponse(inserted);
    }

    @Override
    public AssessmentResponse getAssessmentById(UUID assessmentId) {

        UserResponse currentUser = userAuthenticated.getCurrentUser();

        Assessment assessment = assessmentRepository.findById(assessmentId);

        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }

        AssessmentResponse response = assessmentMapper.toResponse(assessment);

        User assignedBy = userRepository.findUserByInternalId(assessment.getUserId());

        AssignedByResponse assignedByResponse = AssignedByResponse.builder()
                .userId(assignedBy.getUserId())
                .fullName(assignedBy.getFullName())
                .build();

        response.setAssignedBy(assignedByResponse);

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

        return response;
    }

    @Override
    public List<AssessmentResponse> getMyAssessments() {
        User currentUser = userMapper.toUser(userAuthenticated.getCurrentUser());
        List<Assessment> assessments = assessmentRepository.findByUserId(currentUser.getUserId());
        return assessments.stream().map(assessment -> {
            AssessmentResponse response = assessmentMapper.toResponse(assessment);

            User assignedBy = userRepository.findUserByInternalId(assessment.getUserId());

            AssignedByResponse assignedByResponse = AssignedByResponse.builder()
                    .userId(assignedBy.getUserId())
                    .fullName(assignedBy.getFullName())
                    .build();

            response.setAssignedBy(assignedByResponse);

            return response;
        }).toList();
    }

    @Override
    public AssessmentResponse updateAssessment(UUID assessmentId, AssessmentRequest request) {
        Assessment existingAssessment = assessmentRepository.findById(assessmentId);
        if (existingAssessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }

        User currentUser = userMapper.toUser(userAuthenticated.getCurrentUser());

        if (!existingAssessment.getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("You do not have permission to update this assessment");
        }

        Subject subject = subjectRepository.findById(request.getSubjectId());
        if (subject == null || subject.isDeleted()) {
            throw new ResourceNotFoundException("Subject not found with id: " + request.getSubjectId());
        }

        Assessment updateData = assessmentMapper.toEntity(request);
        updateData.setAssessmentId(assessmentId);
        updateData.setUserId(existingAssessment.getUserId());
        updateData.setStatus(existingAssessment.getStatus());
        updateData.setCreatedTimeZone(existingAssessment.getCreatedTimeZone());

        assessmentRepository.update(updateData);
        
        AssessmentResponse response = assessmentMapper.toResponse(updateData);
        response.setSubject(subjectMapper.toResponse(subject));


        User assignedBy = userRepository.findUserByInternalId(assessmentId);

        AssignedByResponse assignedByResponse = AssignedByResponse.builder()
                .userId(assignedBy.getUserId())
                .fullName(assignedBy.getFullName())
                .build();

        response.setAssignedBy(assignedByResponse);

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

        assessmentRepository.softDelete(assessmentId);
    }

    @Override
    public AssessmentAssignResponse assignAssessment(AssessmentAssignRequest request) {
        Assessment assessment = assessmentRepository.findById(request.getAssessmentId());
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + request.getAssessmentId());
        }

        User currentUser = userMapper.toUser(userAuthenticated.getCurrentUser());
        if (!assessment.getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("You do not have permission to assign this assessment");
        }

        if (assessmentAssignRepository.existsByClassroomIdAndAssessmentId(request.getClassroomId(), request.getAssessmentId())) {
            throw new ConflictException("Assessment is already assigned to this classroom");
        }

        if(!request.getClassroomId().equals(MOCKUP_CLASSROOM_ID)){
            throw new ResourceNotFoundException("Classroom not found with id: " + request.getClassroomId());
        }

        AssessmentAssign assessmentAssign = assessmentMapper.toAssignEntity(request);
        assessmentAssignRepository.insert(assessmentAssign);

        return assessmentMapper.toAssignResponse(assessmentAssign);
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

    @Override
    public List<AssessmentResponse> getAllAssessments(Integer page, Integer size, AssessmentSortBy sortBy) {

        if(page < 1) page = 1;
        if(size < 1) size = 10;

        return assessmentMapper.toResponseList(assessmentRepository.findAll((page - 1) * size, size, sortBy));
    }
}