package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.mapper.GradeMapper;
import org.hrdroom.hrdroombackend.mapper.SubmissionMapper;
import org.hrdroom.hrdroombackend.model.entity.*;
import org.hrdroom.hrdroombackend.model.enumeration.*;
import org.hrdroom.hrdroombackend.model.request.GradeRequest;
import org.hrdroom.hrdroombackend.model.request.NotificationRequest;
import org.hrdroom.hrdroombackend.model.request.SubmissionRequest;
import org.hrdroom.hrdroombackend.model.response.GradeResponse;
import org.hrdroom.hrdroombackend.model.response.SubmissionResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.*;
import org.hrdroom.hrdroombackend.service.NotificationService;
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
    private final GradeRepository gradeRepository;
    private final UserRepository userRepository;
    private final SubmissionMapper submissionMapper;
    private final GradeMapper gradeMapper;
    private final S3Utils s3Utils;
    private final UserAuthenticated userAuthenticated;
    private final NotificationService notificationService;
    private final AssessmentAssignRepository assessmentAssignRepository;

    @Transactional
    @Override
    public SubmissionResponse createSubmission(SubmissionRequest submissionRequest, MultipartFile file) {

        if((submissionRequest.getLink() == null || submissionRequest.getLink().isEmpty()) && file == null) {
            throw new BadRequestException("Submission must have link or file.");
        }

        UserResponse user = requireCurrentStudent();
        Assessment assessment = assessmentRepository.findById(submissionRequest.getAssessmentId());

        if(assessment == null || assessment.getIsDeleted()){
            throw new ResourceNotFoundException("Assessment not found with id: " + submissionRequest.getAssessmentId());
        }

        User currentStudent = userRepository.findUserById(user.getUserId());
        if (currentStudent == null
                || currentStudent.getClassroomId() == null
                || !assessmentAssignRepository.existsByClassroomIdAndAssessmentId(
                currentStudent.getClassroomId(), assessment.getAssessmentId())) {
            throw new ForbiddenAccessException("You can only submit assessments assigned to your classroom.");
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

        submission.setUser(currentStudent);
        submission.setSubmittedAt(Instant.now());
        submission.setUpdatedAt(Instant.now());
        submission.setAssessment(assessment);

        submission = submissionRepository.save(submission);

        if(submissionRequest.getLink() != null) {
            SubmissionResource submissionResource = SubmissionResource.builder()
                    .submissionId(submission.getSubmissionId())
                    .fileName("Resource Link")
                    .resourceUrl(submissionRequest.getLink())
                    .mimeType("text/plain")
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

        // Notify teacher
        notificationService.createNotification(NotificationRequest.builder()
                .title("New Submission")
                .content("Student " + currentStudent.getFullName() + " has submitted work for \"" + assessment.getTitle() + "\".")
                .type(NotificationType.SUBMISSION_RECEIVED)
                .sendToUserIds(List.of(assessment.getUserId()))
                .build());


        return submissionResponse;
    }

    private SubmissionResponse mapToResponse(Submission submission) {
        SubmissionResponse response = submissionMapper.toResponse(submission);
        response.setStudentName(submission.getUser().getFullName());
        response.setAssessmentTitle(submission.getAssessment().getTitle());

        List<SubmissionResource> resources = submissionResourceRepository.findAllBySubmissionId(submission.getSubmissionId());
        resources.forEach(res -> res.setResourceType(
                !Objects.equals(res.getMimeType(), ResourceType.LINK.name()) ? ResourceType.FILE : ResourceType.LINK
        ));
        response.setSubmissionResources(resources);

        Grade grade = gradeRepository.findBySubmissionId(submission.getSubmissionId());
        if (grade != null) {
            GradeResponse gradeResponse = gradeMapper.toResponse(grade);
            User grader = userRepository.findUserById(grade.getUserId());
            if (grader != null) {
                gradeResponse.setGraderName(grader.getFullName());
            }
            response.setGrade(gradeResponse);
        }

        return response;
    }

    @Override
    public SubmissionResponse getSubmissionById(UUID submissionId) {

        Submission submission = submissionRepository.findById(submissionId);

        if(submission == null){
            throw new ResourceNotFoundException("Submission not found with id: " + submissionId);
        }

        validateSubmissionAccess(submission);

        return mapToResponse(submission);
    }

    @Override
    public List<SubmissionResponse> getSubmissionByAssessmentId(UUID assessmentId) {
        UserResponse currentUser = requireCurrentTeacher();
        Assessment assessment = assessmentRepository.findById(assessmentId);
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }
        if (!assessment.getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("You can only view submissions for assessments you created.");
        }

        List<Submission> submissions = submissionRepository.findByAssessmentId(assessmentId);

        if(submissions.isEmpty()){
            throw new ResourceNotFoundException("Submission not found with this assessment id: " + assessmentId);
        }

        return submissions.stream().map(this::mapToResponse).toList();
    }

    @Override
    public List<SubmissionResponse> getMySubmissionByAssessmentId(UUID assessmentId) {

        UUID userId = requireCurrentStudent().getUserId();
        List<Submission> submissions = submissionRepository.findCurrentUserByAssessmentId(userId,assessmentId);

        if(submissions.isEmpty()){
            throw new ResourceNotFoundException("You have not submitted this assessment yet");
        }

        return submissions.stream().map(this::mapToResponse).toList();
    }

    @Override
    public List<SubmissionResponse> getAllSubmissions(Integer page, Integer size) {
        UserResponse currentUser = requireCurrentTeacher();
        int offset = (page - 1) * size;
        List<Submission> submissions = submissionRepository.findAllByTeacherId(currentUser.getUserId(), offset, size);
        return submissions.stream().map(this::mapToResponse).toList();
    }

    @Transactional
    @Override
    public void deleteSubmission(UUID id) {
        Submission submission = submissionRepository.findById(id);
        if (submission == null) {
            throw new ResourceNotFoundException("Submission not found with id: " + id);
        }
        validateStudentOwnsSubmission(submission);
        submissionRepository.softDelete(id);
    }

    @Transactional
    @Override
    public void updateSubmission(UUID id, SubmissionRequest submissionRequest) {
        Submission submission = submissionRepository.findById(id);
        if (submission == null) {
            throw new ResourceNotFoundException("Submission not found with id: " + id);
        }
        validateStudentOwnsSubmission(submission);
        
        submission.setStudentNotes(submissionRequest.getStudentNotes());
        submissionRepository.update(submission);
    }

    @Transactional
    @Override
    public void updateSubmissionStatus(UUID id, SubmissionStatus status) {
        Submission submission = submissionRepository.findById(id);
        if (submission == null) {
            throw new ResourceNotFoundException("Submission not found with id: " + id);
        }
        validateSubmissionAccess(submission);
        submissionRepository.updateStatus(id, status.name());
    }

    @Transactional
    @Override
    public void gradeSubmission(GradeRequest gradeRequest) {
        Submission submission = submissionRepository.findById(gradeRequest.getSubmissionId());
        if (submission == null) {
            throw new ResourceNotFoundException("Submission not found with id: " + gradeRequest.getSubmissionId());
        }

        UserResponse currentUser = userAuthenticated.getCurrentUser();

        if (!currentUser.getRole().equals(UserRole.TEACHER.getValue())) {
            throw new ForbiddenAccessException("Only teachers can grade submissions.");
        }

        Assessment assessment = submission.getAssessment();
        if (assessment == null || !assessment.getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("You can only grade submissions for assessments you created.");
        }
        
        Grade existingGrade = gradeRepository.findBySubmissionId(gradeRequest.getSubmissionId());
        if (existingGrade != null) {
            existingGrade.setScore(gradeRequest.getScore());
            existingGrade.setFeedback(gradeRequest.getFeedback());
            existingGrade.setGradedAt(Instant.now());
            existingGrade.setUserId(currentUser.getUserId());
            gradeRepository.update(existingGrade);
        } else {
            Grade newGrade = Grade.builder()
                    .score(gradeRequest.getScore())
                    .feedback(gradeRequest.getFeedback())
                    .gradedAt(Instant.now())
                    .submissionId(submission.getSubmissionId())
                    .userId(currentUser.getUserId())
                    .build();
            gradeRepository.insert(newGrade);
        }

        submissionRepository.updateStatus(submission.getSubmissionId(), SubmissionStatus.GRADED.name());

        // Notify student
        notificationService.createNotification(NotificationRequest.builder()
                .title("Submission Graded")
                .content("Your submission for \"" + assessment.getTitle() + "\" has been graded. Score: " + gradeRequest.getScore())
                .type(NotificationType.SUBMISSION_GRADED)
                .sendToUserIds(List.of(submission.getUser().getUserId()))
                .build());
    }

    private UserResponse requireCurrentStudent() {
        UserResponse currentUser = userAuthenticated.getCurrentUser();
        if (!UserRole.STUDENT.getValue().equalsIgnoreCase(currentUser.getRole())) {
            throw new ForbiddenAccessException("Only students can submit work.");
        }
        return currentUser;
    }

    private UserResponse requireCurrentTeacher() {
        UserResponse currentUser = userAuthenticated.getCurrentUser();
        if (!UserRole.TEACHER.getValue().equalsIgnoreCase(currentUser.getRole())) {
            throw new ForbiddenAccessException("Only teachers can access this submission data.");
        }
        return currentUser;
    }

    private void validateSubmissionAccess(Submission submission) {
        UserResponse currentUser = userAuthenticated.getCurrentUser();
        if (UserRole.STUDENT.getValue().equalsIgnoreCase(currentUser.getRole())) {
            validateStudentOwnsSubmission(submission, currentUser);
            return;
        }
        if (UserRole.TEACHER.getValue().equalsIgnoreCase(currentUser.getRole())) {
            Assessment assessment = submission.getAssessment();
            if (assessment == null || !assessment.getUserId().equals(currentUser.getUserId())) {
                throw new ForbiddenAccessException("You can only access submissions for assessments you created.");
            }
            return;
        }
        throw new ForbiddenAccessException("You are not allowed to access this submission.");
    }

    private void validateStudentOwnsSubmission(Submission submission) {
        validateStudentOwnsSubmission(submission, requireCurrentStudent());
    }

    private void validateStudentOwnsSubmission(Submission submission, UserResponse currentUser) {
        if (submission.getUser() == null || !currentUser.getUserId().equals(submission.getUser().getUserId())) {
            throw new ForbiddenAccessException("You can only access your own submission.");
        }
    }
}
