package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.mapper.AssessmentMapper;
import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.request.AssessmentRequest;
import org.hrdroom.hrdroombackend.model.response.AssessmentResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.service.AssessmentService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final AssessmentMapper assessmentMapper;
    private final UserAuthenticated userAuthenticated;
    private final UserMapper userMapper;

    @Override
    public AssessmentResponse createAssessment(AssessmentRequest request) {
        User currentUser = userMapper.toUser(userAuthenticated.getCurrentUser());
        Assessment assessment = assessmentMapper.toEntity(request);
        assessment.setUserId(currentUser.getUserId());

        assessmentRepository.insert(assessment);
        return assessmentMapper.toResponse(assessment);
    }

    @Override
    public AssessmentResponse getAssessmentById(UUID assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId);
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }
        return assessmentMapper.toResponse(assessment);
    }

    @Override
    public List<AssessmentResponse> getMyAssessments() {
        User currentUser = userMapper.toUser(userAuthenticated.getCurrentUser());
        List<Assessment> assessments = assessmentRepository.findByUserId(currentUser.getUserId());
        return assessmentMapper.toResponseList(assessments);
    }

    @Override
    public AssessmentResponse updateAssessment(UUID assessmentId, AssessmentRequest request) {
        Assessment existingAssessment = assessmentRepository.findById(assessmentId);
        if (existingAssessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }

        Assessment updateData = assessmentMapper.toEntity(request);
        updateData.setAssessmentId(assessmentId);
        updateData.setUserId(existingAssessment.getUserId());

        assessmentRepository.update(updateData);
        return assessmentMapper.toResponse(updateData);
    }

    @Override
    public void deleteAssessment(UUID assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId);
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }
        assessmentRepository.softDelete(assessmentId);
    }
}
