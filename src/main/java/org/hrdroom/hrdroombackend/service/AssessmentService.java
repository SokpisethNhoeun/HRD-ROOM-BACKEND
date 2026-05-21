package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.enumeration.AssessmentStatus;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentType;
import org.hrdroom.hrdroombackend.model.enumeration.assessment.AssessmentSortBy;
import org.hrdroom.hrdroombackend.model.request.AssessmentAssignRequest;
import org.hrdroom.hrdroombackend.model.request.AssessmentRequest;
import org.hrdroom.hrdroombackend.model.response.AssessmentAssignResponse;
import org.hrdroom.hrdroombackend.model.response.AssessmentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface AssessmentService {
    AssessmentResponse createAssessment(AssessmentRequest request, List<MultipartFile> files);
    AssessmentResponse getAssessmentById(UUID assessmentId);
    List<AssessmentResponse> getMyAssessments();
    AssessmentResponse updateAssessment(UUID assessmentId, AssessmentRequest request, List<MultipartFile> files);
    void deleteAssessment(UUID assessmentId);
    List<AssessmentAssignResponse> assignAssessment(AssessmentAssignRequest request);
    void unassignAssessment(UUID assessmentAssignId);
    List<AssessmentAssignResponse> getAssignmentsByAssessmentId(UUID assessmentId);
    List<AssessmentAssignResponse> getAssignmentsByClassroomId(UUID classroomId);
    List<AssessmentResponse> getAllAssessments(Integer page, Integer size, AssessmentSortBy sortBy, AssessmentStatus status,
                                               AssessmentType type, UUID subjectId);
}
