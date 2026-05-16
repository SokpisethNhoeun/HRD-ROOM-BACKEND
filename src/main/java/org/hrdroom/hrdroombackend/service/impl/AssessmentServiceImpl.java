package org.hrdroom.hrdroombackend.service.impl;

import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.Subject;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.ConflictException;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.mapper.AssessmentMapper;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.AssessmentAssign;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentStatus;
import org.hrdroom.hrdroombackend.model.enumeration.assessment.AssessmentSortBy;
import org.hrdroom.hrdroombackend.model.request.AssessmentAssignRequest;
import org.hrdroom.hrdroombackend.model.request.AssessmentRequest;
import org.hrdroom.hrdroombackend.model.response.AssessmentAssignResponse;
import org.hrdroom.hrdroombackend.model.response.AssessmentResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentAssignRepository;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.SubjectRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.service.AssessmentService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;

import java.util.List;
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

        return assessmentRepository.insert(assessment);
    }

    @Override
    public AssessmentResponse getAssessmentById(UUID assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId);
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }
        AssessmentResponse response = assessmentMapper.toResponse(assessment);
        response.setSubject(subjectRepository.findById(assessment.getSubjectId()));
        response.setCreatedBy(userRepository.findUserByInternalId(assessment.getUserId()));
        return response;
    }

    @Override
    public List<AssessmentResponse> getMyAssessments() {
        User currentUser = userMapper.toUser(userAuthenticated.getCurrentUser());
        List<Assessment> assessments = assessmentRepository.findByUserId(currentUser.getUserId());
        return assessments.stream().map(assessment -> {
            AssessmentResponse response = assessmentMapper.toResponse(assessment);
            response.setSubject(subjectRepository.findById(assessment.getSubjectId()));
            response.setCreatedBy(userRepository.findUserByInternalId(assessment.getUserId()));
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
        response.setSubject(subject);
        response.setCreatedBy(userRepository.findUserByInternalId(updateData.getUserId()));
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

        return assessmentRepository.findAll((page - 1) * size, size, sortBy);
    }
}