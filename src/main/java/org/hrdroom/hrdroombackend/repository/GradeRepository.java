package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.Grade;

import java.util.UUID;

@Mapper
public interface GradeRepository {

    @Insert("""
        INSERT INTO grades (score, feedback, graded_at, submission_id, user_id)
        VALUES (#{score}, #{feedback}, #{gradedAt}, #{submissionId}, #{userId})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "gradeId", keyColumn = "grade_id")
    void insert(Grade grade);

    @Select("SELECT * FROM grades WHERE grade_id = #{gradeId}")
    @Results(id = "GradeMap", value = {
            @Result(property = "gradeId", column = "grade_id"),
            @Result(property = "gradedAt", column = "graded_at"),
            @Result(property = "submissionId", column = "submission_id"),
            @Result(property = "userId", column = "user_id")
    })
    Grade findById(UUID gradeId);

    @Select("SELECT * FROM grades WHERE submission_id = #{submissionId}")
    @ResultMap("GradeMap")
    Grade findBySubmissionId(UUID submissionId);

    @Update("""
        UPDATE grades SET
            score = #{score},
            feedback = #{feedback},
            graded_at = #{gradedAt},
            user_id = #{userId}
        WHERE grade_id = #{gradeId}
    """)
    void update(Grade grade);

    @Delete("DELETE FROM grades WHERE grade_id = #{gradeId}")
    void delete(UUID gradeId);
}
