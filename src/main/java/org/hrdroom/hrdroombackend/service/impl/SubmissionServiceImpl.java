package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.mapper.SubmissionMapper;
import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.*;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentStatus;
import org.hrdroom.hrdroombackend.model.enumeration.ResourceType;
import org.hrdroom.hrdroombackend.model.enumeration.StorageFolder;
import org.hrdroom.hrdroombackend.model.enumeration.SubmissionStatus;
import org.hrdroom.hrdroombackend.model.request.SubmissionRequest;
import org.hrdroom.hrdroombackend.model.response.SubmissionResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.SubmissionRepository;
import org.hrdroom.hrdroombackend.repository.SubmissionResourceRepository;
import org.hrdroom.hrdroombackend.service.SubmissionService;
import org.hrdroom.hrdroombackend.utils.S3Utils;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final AssessmentRepository assessmentRepository;
    private final SubmissionRepository submissionRepository;
    private final SubmissionResourceRepository submissionResourceRepository;
    private final SubmissionMapper submissionMapper;
    private final S3Utils s3Utils;
    private final UserAuthenticated userAuthenticated;
    private final UserMapper userMapper;

    @Transactional
    @Override
    public SubmissionResponse createSubmission(SubmissionRequest submissionRequest, MultipartFile file) {

        if((submissionRequest.getLink() == null || submissionRequest.getLink().isEmpty()) && file == null) {
            throw new BadRequestException("Submission must have link or file.");
        }

        UserResponse user = userAuthenticated.getCurrentUser();
        Assessment assessment = assessmentRepository.findById(submissionRequest.getAssessmentId());

        if(assessment == null || assessment.getIsDeleted()){
            throw new ResourceNotFoundException("Assessment not found with id: " + submissionRequest.getAssessmentId());
        }

        if(assessment.getStatus().equals(AssessmentStatus.CLOSED)){
           throw new BadRequestException("This assessment is closed. You cannot create a new submission.");
        }

        Submission submission = submissionMapper.toEntity(submissionRequest);

        if(!Instant.now().isBefore(assessment.getDueAt()) && !assessment.getAllowLateSubmissions()){
            submission.setStatus(SubmissionStatus.LATE);
        }

        if(Instant.now().isBefore(assessment.getDueAt())){
            submission.setStatus(SubmissionStatus.SUBMITTED);
        }

        List<Submission> submissions = submissionRepository.findCurrentUserByAssessmentId(user.getUserId(), assessment.getAssessmentId());

        if(!submissions.isEmpty()){
            submission.setStatus(SubmissionStatus.RESUBMITTED);
        }

        submission.setUser(userMapper.toUser(user));
        submission.setSubmittedAt(Instant.now());
        submission.setUpdatedAt(Instant.now());
        submission.setAssessment(assessment);

        submission = submissionRepository.save(submission);

        if(submissionRequest.getLink() != null) {
            SubmissionResource submissionResource = SubmissionResource.builder()
                    .submissionId(submission.getSubmissionId())
                    .fileName(ResourceType.LINK.name())
                    .resourceUrl(submissionRequest.getLink())
                    .mimeType(ResourceType.LINK.name())
                    .fileSize(null)
                    .resourceType(ResourceType.LINK)
                    .uploadedAt(Instant.now())
                    .build();

            submissionResourceRepository.save(submissionResource);
        }

        if(file != null) {
            FileMetaData fileMetaData = s3Utils.uploadFile(StorageFolder.SUBMISSIONS, file);

            SubmissionResource submissionResource = SubmissionResource.builder()
                    .submissionId(submission.getSubmissionId())
                    .fileName(fileMetaData.getFileName())
                    .resourceUrl(fileMetaData.getResourceUrl())
                    .mimeType(fileMetaData.getMimeType())
                    .fileSize(fileMetaData.getFileSize())
                    .resourceType(ResourceType.FILE)
                    .uploadedAt(Instant.now())
                    .build();

            submissionResourceRepository.save(submissionResource);
        }

        SubmissionResponse submissionResponse = submissionMapper.toResponse(submission);

        submissionResponse.setStudentName(submission.getUser().getFullName());
        submissionResponse.setAssessmentTitle(submission.getAssessment().getTitle());

        List<SubmissionResource> submissionResources = submissionResourceRepository.findAllBySubmissionId(submission.getSubmissionId());

        submissionResources = submissionResources.stream().map(submissionResource -> {
            submissionResource
                    .setResourceType(!Objects.equals(submissionResource.getMimeType(), ResourceType.LINK.name()) ? ResourceType.FILE : ResourceType.LINK);
            return submissionResource;
        }).toList();

        submissionResponse.setSubmissionResources(submissionResources);

        return submissionResponse;
    }

    @Override
    public SubmissionResponse getSubmissionById(UUID submissionId) {

        Submission submission = submissionRepository.findById(submissionId);

        if(submission == null){
            throw new ResourceNotFoundException("Submission not found with id: " + submissionId);
        }

        return submissionMapper.toResponse(submission);
    }

    @Override
    public List<SubmissionResponse> getSubmissionByAssessmentId(UUID assessmentId) {

        List<Submission> submissions = submissionRepository.findByAssessmentId(assessmentId);

        if(submissions.isEmpty()){
            throw new ResourceNotFoundException("Submission not found with this assessment id: " + assessmentId);
        }

        return submissions.stream().map(submission -> SubmissionResponse.builder()
                .submissionId(submission.getSubmissionId())
                .status(submission.getStatus())
                .submittedAt(submission.getSubmittedAt())
                .isResubmission(submission.getIsResubmission())
                .studentName(submission.getUser().getFullName())
                .assessmentTitle(submission.getAssessment().getTitle())
                .submissionResources(submissionResourceRepository.findAllBySubmissionId(submission.getSubmissionId()).stream().map(submissionResource -> {
                    submissionResource
                            .setResourceType(!Objects.equals(submissionResource.getMimeType(), ResourceType.LINK.name()) ? ResourceType.FILE : ResourceType.LINK);
                    return submissionResource;
                }).toList())
                .build()).toList();
    }

    @Override
    public List<SubmissionResponse> getMySubmissionByAssessmentId(UUID assessmentId) {

        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        List<Submission> submissions = submissionRepository.findCurrentUserByAssessmentId(userId,assessmentId);

        if(submissions.isEmpty()){
            throw new ResourceNotFoundException("You have not submitted this assessment yet");
        }

        return submissions.stream().map(submission -> SubmissionResponse.builder()
                .submissionId(submission.getSubmissionId())
                .status(submission.getStatus())
                .submittedAt(submission.getSubmittedAt())
                .isResubmission(submission.getIsResubmission())
                .studentName(submission.getUser().getFullName())
                .assessmentTitle(submission.getAssessment().getTitle())
                .submissionResources(submissionResourceRepository.findAllBySubmissionId(submission.getSubmissionId()))
                .build()).toList();
    }

    @Override
    public List<SubmissionResponse> getAllSubmissions(Integer page, Integer size) {
        return List.of();
    }

    @Override
    public void deleteSubmission(UUID id) {

    }

    @Override
    public void updateSubmission(UUID id, SubmissionRequest submissionRequest) {

    }

    @Override
    public void updateSubmissionStatus(UUID id, SubmissionStatus status) {

    }
}
