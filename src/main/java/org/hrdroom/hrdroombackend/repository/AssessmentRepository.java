package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.enumeration.assessment.AssessmentSortBy;
import org.hrdroom.hrdroombackend.model.response.AssessmentResponse;

import java.util.List;
import java.util.UUID;

@Mapper
public interface AssessmentRepository {

    @Select("""
    INSERT INTO assessments (title, grading_rubric, description, max_score, assessment_type, status, start_at, due_at, 
                           required_daily_minutes, allow_late_submissions, created_time_zone, user_id, subject_id)
    VALUES (#{title}, #{gradingRubric}, #{description}, #{maxScore}, #{assessmentType}::assessment_type_enum, 
            #{status}::assessment_status_enum, #{startAt}, #{dueAt}, #{requiredDailyMinutes}, #{allowLateSubmissions}, 
            #{createdTimeZone}, #{userId}, #{subjectId})
    RETURNING *;
    """)
    @Result(property = "subject", column = "subject_id", one = @One(select = "org.hrdroom.hrdroombackend.repository.SubjectRepository.findById"))
    @Result(property = "createdBy", column = "user_id", one = @One(select = "org.hrdroom.hrdroombackend.repository.UserRepository.findUserByInternalId"))
    AssessmentResponse insert(Assessment assessment);

    @Select("SELECT * FROM assessments WHERE assessment_id = #{assessmentId} AND is_deleted = false")
    Assessment findById(UUID assessmentId);

    @Result(property = "subject", column = "subject_id", one = @One(select = "org.hrdroom.hrdroombackend.repository.SubjectRepository.findById"))
    @Result(property = "createdBy", column = "user_id", one = @One(select = "org.hrdroom.hrdroombackend.repository.UserRepository.findUserByInternalId"))
    @Select("SELECT * FROM assessments WHERE is_deleted = false ORDER BY #{sortBy.value} OFFSET #{page} LIMIT #{size}")
    List<AssessmentResponse> findAll(Integer page, Integer size, AssessmentSortBy sortBy);

    @Select("SELECT * FROM assessments WHERE user_id = #{userId} AND is_deleted = false ORDER BY created_at DESC")
    List<Assessment> findByUserId(UUID userId);

    @Update("""
    UPDATE assessments SET
        title = #{title},
        grading_rubric = #{gradingRubric},
        description = #{description},
        max_score = #{maxScore},
        assessment_type = #{assessmentType}::assessment_type_enum,
        status = #{status}::assessment_status_enum,
        start_at = #{startAt},
        due_at = #{dueAt},
        required_daily_minutes = #{requiredDailyMinutes},
        allow_late_submissions = #{allowLateSubmissions},
        created_time_zone = #{createdTimeZone},
        subject_id = #{subjectId},
        updated_at = CURRENT_TIMESTAMP
    WHERE assessment_id = #{assessmentId}
    """)
    void update(Assessment assessment);

    @Update("UPDATE assessments SET is_deleted = true, updated_at = CURRENT_TIMESTAMP WHERE assessment_id = #{assessmentId}")
    void softDelete(UUID assessmentId);
}
