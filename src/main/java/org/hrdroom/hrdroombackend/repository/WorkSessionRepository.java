package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.WorkSession;

import java.util.List;
import java.util.UUID;

@Mapper
public interface WorkSessionRepository {

    @Insert("""
        INSERT INTO work_sessions (started_at, ended_at, user_id, assessment_id)
        VALUES (#{startedAt}, #{endedAt}, #{userId}, #{assessmentId})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "workSessionId", keyColumn = "work_session_id")
    void insert(WorkSession workSession);

    @Select("SELECT * FROM work_sessions WHERE work_session_id = #{id}")
    @Results(id = "WorkSessionMap", value = {
            @Result(property = "workSessionId", column = "work_session_id"),
            @Result(property = "startedAt", column = "started_at"),
            @Result(property = "endedAt", column = "ended_at"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "assessmentId", column = "assessment_id")
    })
    WorkSession findById(UUID id);

    @Select("""
        SELECT ws.*
        FROM work_sessions ws
        JOIN users u ON u.user_id = ws.user_id
        JOIN roles r ON r.role_id = u.role_id
        WHERE ws.assessment_id = #{assessmentId}
          AND lower(r.role_name) = 'student'
    """)
    @ResultMap("WorkSessionMap")
    List<WorkSession> findByAssessmentId(UUID assessmentId);

    @Select("""
        SELECT ws.*
        FROM work_sessions ws
        JOIN users u ON u.user_id = ws.user_id
        JOIN roles r ON r.role_id = u.role_id
        WHERE ws.user_id = #{userId}
          AND lower(r.role_name) = 'student'
    """)
    @ResultMap("WorkSessionMap")
    List<WorkSession> findByUserId(UUID userId);

    @Select("""
        SELECT ws.*
        FROM work_sessions ws
        JOIN users u ON u.user_id = ws.user_id
        JOIN roles r ON r.role_id = u.role_id
        WHERE ws.user_id = #{userId}
          AND ws.assessment_id = #{assessmentId}
          AND lower(r.role_name) = 'student'
    """)
    @ResultMap("WorkSessionMap")
    List<WorkSession> findByUserIdAndAssessmentId(@Param("userId") UUID userId, @Param("assessmentId") UUID assessmentId);

    @Select("""
        SELECT ws.*
        FROM work_sessions ws
        JOIN users u ON u.user_id = ws.user_id
        JOIN roles r ON r.role_id = u.role_id
        WHERE ws.user_id = #{userId}
          AND ws.assessment_id = #{assessmentId}
          AND ws.ended_at IS NULL
          AND lower(r.role_name) = 'student'
        LIMIT 1
    """)
    @ResultMap("WorkSessionMap")
    WorkSession findActiveSessionByUserIdAndAssessmentId(@Param("userId") UUID userId, @Param("assessmentId") UUID assessmentId);

    @Update("UPDATE work_sessions SET ended_at = #{endedAt} WHERE work_session_id = #{workSessionId}")
    void update(WorkSession workSession);

    @Delete("DELETE FROM work_sessions WHERE work_session_id = #{id}")
    void delete(UUID id);
}
