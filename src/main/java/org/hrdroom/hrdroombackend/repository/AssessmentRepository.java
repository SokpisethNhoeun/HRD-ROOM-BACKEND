package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.Assessment;

import java.util.List;
import java.util.UUID;

@Mapper
public interface AssessmentRepository {

    @Select("""
    INSERT INTO assessments (title, grading_rubric, description, max_score, assessment_type, status, start_at, due_at, 
                           required_daily_minutes, allow_late_submissions, created_time_zone, user_id, subject_id)
    VALUES (#{title}, #{gradingRubric}, #{description}, #{maxScore}, 
            #{assessmentType}::assessment_type_enum, #{status}::assessment_status_enum, #{startAt}, #{dueAt}, #{requiredDailyMinutes}, #{allowLateSubmissions}, 
            #{createdTimeZone}, #{userId}, #{subjectId})
    RETURNING *;
    """)
    @Results(id = "AssessmentMap", value = {
        @Result(property = "subjectId", column = "subject_id"),
        @Result(property = "subject", column = "subject_id", one = @One(select = "org.hrdroom.hrdroombackend.repository.SubjectRepository.findById"))
    })
    Assessment insert(Assessment assessment);

    @Select("SELECT * FROM assessments WHERE assessment_id = #{assessmentId} AND is_deleted = false")
    @ResultMap("AssessmentMap")
    Assessment findById(UUID assessmentId);

    @ResultMap("AssessmentMap")
    @Select("""
        <script>
        SELECT * FROM assessments 
        WHERE is_deleted = false
        <if test='status != null'>
          AND status = #{status}::assessment_status_enum
        </if>
        <if test='type != null'>
          AND assessment_type = #{type}::assessment_type_enum
        </if>
        <if test='subjectId != null'>
          AND subject_id = #{subjectId}
        </if>
        ORDER BY ${sortBy} DESC
        OFFSET #{offset} LIMIT #{size}
        </script>
    """)
    List<Assessment> findAll(@Param("offset") Integer offset, @Param("size") Integer size, @Param("sortBy") String sortBy, @Param("status") String status, @Param("type") String type, @Param("subjectId") java.util.UUID subjectId);

    @ResultMap("AssessmentMap")
    @Select("SELECT * FROM assessments WHERE user_id = #{userId} AND is_deleted = false ORDER BY created_at DESC")
    List<Assessment> findByUserId(UUID userId);

    @ResultMap("AssessmentMap")
    @Select("""
        SELECT a.* FROM assessments a
        JOIN assessment_assigns aa ON a.assessment_id = aa.assessment_id
        WHERE aa.classroom_id = #{classroomId} AND a.is_deleted = false
        ORDER BY a.created_at DESC
    """)
    List<Assessment> findByClassroomId(UUID classroomId);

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
