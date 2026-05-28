package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.Submission;
import org.hrdroom.hrdroombackend.model.response.StudentScoreRow;

import java.time.Instant;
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
    @Select("SELECT * FROM submissions WHERE submission_id = #{submissionId} AND is_deleted = false")
    Submission findById(UUID submissionId);

    @ResultMap("submissionMapper")
    @Select("SELECT * FROM submissions WHERE assessment_id = #{assessmentId} AND is_deleted = false")
    List<Submission> findByAssessmentId(UUID assessmentId);

    @ResultMap("submissionMapper")
    @Select("""
        SELECT *
        FROM submissions
        WHERE assessment_id = #{assessmentId}
          AND user_id = #{userId}
          AND is_deleted = false
    """)
    List<Submission> findCurrentUserByAssessmentId(@Param("userId") UUID userId,
                                                   @Param("assessmentId") UUID assessmentId);

    @Results(id = "studentScoreRowMap", value = {
            @Result(property = "userId", column = "user_id"),
            @Result(property = "assessmentId", column = "assessment_id"),
            @Result(property = "submissionId", column = "submission_id"),
            @Result(property = "status", column = "status"),
            @Result(property = "submittedAt", column = "submitted_at"),
            @Result(property = "score", column = "score")
    })
    @Select("""
        SELECT s.user_id, s.assessment_id, s.submission_id, s.status, s.submitted_at, g.score
        FROM submissions s
        LEFT JOIN grades g ON g.submission_id = s.submission_id
        WHERE s.assessment_id = #{assessmentId}
    """)
    List<StudentScoreRow> findScoresByAssessmentId(UUID assessmentId);

    @ResultMap("studentScoreRowMap")
    @Select("""
        SELECT s.user_id, s.assessment_id, s.submission_id, s.status, s.submitted_at, g.score
        FROM submissions s
        LEFT JOIN grades g ON g.submission_id = s.submission_id
        WHERE s.assessment_id = #{assessmentId}
          AND s.submitted_at >= #{startAt}
          AND s.submitted_at <= #{endAt}
    """)
    List<StudentScoreRow> findScoresByAssessmentIdInRange(@Param("assessmentId") UUID assessmentId,
                                                          @Param("startAt") Instant startAt,
                                                          @Param("endAt") Instant endAt);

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
    List<Submission> findAll(@Param("offset") Integer offset, @Param("size") Integer size);

    @ResultMap("submissionMapper")
    @Select("""
        SELECT s.*
        FROM submissions s
        JOIN assessments a ON a.assessment_id = s.assessment_id
        WHERE s.is_deleted = false
          AND a.is_deleted = false
          AND a.user_id = #{teacherId}
        ORDER BY s.submitted_at DESC
        OFFSET #{offset} LIMIT #{size}
    """)
    List<Submission> findAllByTeacherId(@Param("teacherId") UUID teacherId,
                                        @Param("offset") Integer offset,
                                        @Param("size") Integer size);

    @Update("UPDATE submissions SET status = #{status}::submission_status_enum, updated_at = CURRENT_TIMESTAMP WHERE submission_id = #{submissionId}")
    void updateStatus(UUID submissionId, String status);
}
