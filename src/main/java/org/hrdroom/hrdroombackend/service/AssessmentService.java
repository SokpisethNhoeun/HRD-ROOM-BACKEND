package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.enumeration.assessment.AssessmentSortBy;
import org.hrdroom.hrdroombackend.model.request.AssessmentAssignRequest;
import org.hrdroom.hrdroombackend.model.request.AssessmentRequest;
import org.hrdroom.hrdroombackend.model.response.AssessmentAssignResponse;
import org.hrdroom.hrdroombackend.model.response.AssessmentResponse;

import java.util.List;
import java.util.UUID;

public interface AssessmentService {
    AssessmentResponse createAssessment(AssessmentRequest request);
    AssessmentResponse getAssessmentById(UUID assessmentId);
    List<AssessmentResponse> getMyAssessments();
    AssessmentResponse updateAssessment(UUID assessmentId, AssessmentRequest request);
    void deleteAssessment(UUID assessmentId);
    AssessmentAssignResponse assignAssessment(AssessmentAssignRequest request);
    void unassignAssessment(UUID assessmentAssignId);
    List<AssessmentAssignResponse> getAssignmentsByAssessmentId(UUID assessmentId);
    List<AssessmentAssignResponse> getAssignmentsByClassroomId(UUID classroomId);
    List<AssessmentResponse> getAllAssessments(Integer page, Integer size, AssessmentSortBy sortBy);
}
