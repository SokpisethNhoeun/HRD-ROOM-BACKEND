package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.enumeration.SubmissionStatus;
import org.hrdroom.hrdroombackend.model.request.GradeRequest;
import org.hrdroom.hrdroombackend.model.request.SubmissionRequest;
import org.hrdroom.hrdroombackend.model.response.SubmissionResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface SubmissionService {
    SubmissionResponse createSubmission(SubmissionRequest submissionRequest, MultipartFile file);
    SubmissionResponse getSubmissionById(UUID submissionId);
    List<SubmissionResponse> getSubmissionByAssessmentId(UUID assessmentId);
    List<SubmissionResponse> getMySubmissionByAssessmentId(UUID assessmentId);
    List<SubmissionResponse> getAllSubmissions(Integer page, Integer size);

    void deleteSubmission(UUID id);
    void updateSubmission(UUID id, SubmissionRequest submissionRequest);
    void updateSubmissionStatus(UUID id, SubmissionStatus status);

    void gradeSubmission(GradeRequest gradeRequest);
}
