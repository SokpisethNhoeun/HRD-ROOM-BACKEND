package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.Submission;

import java.util.List;
import java.util.UUID;

@Mapper
public interface SubmissionRepository {

    @Select("""
        INSERT INTO submissions(status, submitted_at, student_notes, updated_at, user_id, assessment_id)
        VALUES (#{status}::submission_status_enum, #{submittedAt}, #{studentNotes}, #{updatedAt}, #{user.userId}::uuid, #{assessment.assessmentId}::uuid)
        RETURNING *;
    """)
    @Results(id = "submissionMapper", value = {
            @Result(property = "user", column = "user_id", one = @One(select = "org.hrdroom.hrdroombackend.repository.UserRepository.findUserById")),
            @Result(property = "assessment", column = "assessment_id", one = @One(select = "org.hrdroom.hrdroombackend.repository.AssessmentRepository.findById")),
    })
    Submission save(Submission submission);

    @ResultMap("submissionMapper")
    @Select("SELECT * FROM submissions WHERE submission_id = #{submissionId}")
    Submission findById(UUID submissionId);

    @ResultMap("submissionMapper")
    @Select("SELECT * FROM submissions WHERE assessment_id = #{assessmentId}")
    List<Submission> findByAssessmentId(UUID assessmentId);

    @ResultMap("submissionMapper")
    @Select("SELECT * FROM submissions WHERE assessment_id = #{assessmentId} AND user_id = #{userId}")
    List<Submission> findCurrentUserByAssessmentId(UUID userId, UUID assessmentId);

    @Update("""
        UPDATE submissions SET
            status = #{status}::submission_status_enum,
            is_resubmission = #{isResubmission},
            student_notes = #{studentNotes},
            updated_at = CURRENT_TIMESTAMP
        WHERE submission_id = #{submissionId}
    """)
    void update(Submission submission);

    @Update("UPDATE submissions SET is_deleted = true, updated_at = CURRENT_TIMESTAMP WHERE submission_id = #{submissionId}")
    void softDelete(UUID submissionId);

    @ResultMap("submissionMapper")
    @Select("SELECT * FROM submissions WHERE is_deleted = false ORDER BY submitted_at DESC OFFSET #{offset} LIMIT #{size}")
    List<Submission> findAll(Integer offset, Integer size);

    @Update("UPDATE submissions SET status = #{status}::submission_status_enum, updated_at = CURRENT_TIMESTAMP WHERE submission_id = #{submissionId}")
    void updateStatus(UUID submissionId, String status);
}
