package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.request.AssessmentRequest;
import org.hrdroom.hrdroombackend.model.response.AssessmentResponse;

import java.util.List;
import java.util.UUID;

public interface AssessmentService {
    AssessmentResponse createAssessment(AssessmentRequest request);
    AssessmentResponse getAssessmentById(UUID assessmentId);
    List<AssessmentResponse> getMyAssessments();
    AssessmentResponse updateAssessment(UUID assessmentId, AssessmentRequest request);
    void deleteAssessment(UUID assessmentId);
}
