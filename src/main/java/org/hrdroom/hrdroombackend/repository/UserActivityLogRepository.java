package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.hrdroom.hrdroombackend.model.entity.UserActivityLog;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mapper
public interface UserActivityLogRepository {

    @Select("""
        SELECT ual.user_activity_log_id,
               ual.action_type::text AS action_type,
               ual.metadata::text    AS metadata,
               ual.created_at,
               ual.user_id
        FROM user_activity_logs ual
        JOIN users u ON u.user_id = ual.user_id
        JOIN roles r ON r.role_id = u.role_id
        WHERE ual.user_id = #{userId}
          AND lower(r.role_name) = 'student'
        ORDER BY ual.created_at DESC
        LIMIT #{limit}
    """)
    @Results({
            @Result(property = "userActivityLogId", column = "user_activity_log_id"),
            @Result(property = "actionType",       column = "action_type"),
            @Result(property = "metadata",         column = "metadata"),
            @Result(property = "createdAt",        column = "created_at"),
            @Result(property = "userId",           column = "user_id")
    })
    List<UserActivityLog> findLatestByUserId(@Param("userId") UUID userId,
                                             @Param("limit") int limit);

    @Insert("""
        INSERT INTO user_activity_logs (action_type, metadata, user_id)
        VALUES (#{actionType}::activity_action_type_enum,
                CAST(#{metadata} AS jsonb),
                #{userId})
    """)
    @Options(useGeneratedKeys = true,
             keyProperty = "userActivityLogId,createdAt",
             keyColumn = "user_activity_log_id,created_at")
    void insert(UserActivityLog log);

    @Results(id = "ActivityLogMapper", value = {
            @Result(property = "userActivityLogId", column = "user_activity_log_id"),
            @Result(property = "actionType",       column = "action_type"),
            @Result(property = "metadata",         column = "metadata"),
            @Result(property = "createdAt",        column = "created_at"),
            @Result(property = "userId",           column = "user_id")
    })
    @Select("""
        SELECT ual.user_activity_log_id,
               ual.action_type::text AS action_type,
               ual.metadata::text    AS metadata,
               ual.created_at,
               ual.user_id
        FROM user_activity_logs ual
        JOIN users u ON u.user_id = ual.user_id
        JOIN roles r ON r.role_id = u.role_id
        WHERE ual.user_activity_log_id = #{id}
          AND lower(r.role_name) = 'student'
    """)
    UserActivityLog findById(@Param("id") UUID id);

    @Select("""
        SELECT ual.user_activity_log_id,
               ual.action_type::text AS action_type,
               ual.metadata::text    AS metadata,
               ual.created_at,
               ual.user_id
        FROM user_activity_logs ual
        JOIN users u ON u.user_id = ual.user_id
        JOIN roles r ON r.role_id = u.role_id
        WHERE ual.user_id = #{userId}
          AND ual.action_type = #{type}::activity_action_type_enum
          AND ual.created_at >= #{from}
          AND ual.created_at < #{to}
          AND lower(r.role_name) = 'student'
        ORDER BY ual.created_at DESC
        LIMIT #{size} OFFSET #{offset}
    """)
    @Results(id = "ActivityLogListMapper", value = {
            @Result(property = "userActivityLogId", column = "user_activity_log_id"),
            @Result(property = "actionType",       column = "action_type"),
            @Result(property = "metadata",         column = "metadata"),
            @Result(property = "createdAt",        column = "created_at"),
            @Result(property = "userId",           column = "user_id")
    })
    List<UserActivityLog> findByUserAndTypeBetween(@Param("userId") UUID userId,
                                                   @Param("type") String type,
                                                   @Param("from") Instant from,
                                                   @Param("to") Instant to,
                                                   @Param("offset") int offset,
                                                   @Param("size") int size);

    @Select("""
        SELECT ual.user_activity_log_id,
               ual.action_type::text AS action_type,
               ual.metadata::text    AS metadata,
               ual.created_at,
               ual.user_id
        FROM user_activity_logs ual
        JOIN users u ON u.user_id = ual.user_id
        JOIN roles r ON r.role_id = u.role_id
        WHERE ual.user_id = #{userId}
          AND ual.created_at >= #{from}
          AND ual.created_at < #{to}
          AND lower(r.role_name) = 'student'
        ORDER BY ual.created_at DESC
        LIMIT #{size} OFFSET #{offset}
    """)
    @Results(id = "ActivityLogListMapper2", value = {
            @Result(property = "userActivityLogId", column = "user_activity_log_id"),
            @Result(property = "actionType",       column = "action_type"),
            @Result(property = "metadata",         column = "metadata"),
            @Result(property = "createdAt",        column = "created_at"),
            @Result(property = "userId",           column = "user_id")
    })
    List<UserActivityLog> findByUserBetween(@Param("userId") UUID userId,
                                            @Param("from") Instant from,
                                            @Param("to") Instant to,
                                            @Param("offset") int offset,
                                            @Param("size") int size);

    @Delete("""
        DELETE FROM user_activity_logs WHERE user_activity_log_id = #{id}
    """)
    int deleteById(@Param("id") UUID id);

    @Select("""
        SELECT ual.action_type::text AS action_type,
               COUNT(*) AS count
        FROM user_activity_logs ual
        JOIN users u ON u.user_id = ual.user_id
        JOIN roles r ON r.role_id = u.role_id
        WHERE ual.user_id = #{userId}
          AND ual.created_at >= #{from}
          AND lower(r.role_name) = 'student'
        GROUP BY ual.action_type
    """)
    List<Map<String, Object>> summaryByType(@Param("userId") UUID userId,
                                            @Param("from") Instant from);

    @Select("""
        SELECT ual.user_activity_log_id,
               ual.action_type::text AS action_type,
               ual.metadata::text    AS metadata,
               ual.created_at,
               ual.user_id
        FROM user_activity_logs ual
        JOIN users u ON u.user_id = ual.user_id
        JOIN roles r ON r.role_id = u.role_id
        WHERE ual.action_type = #{type}::activity_action_type_enum
          AND ual.created_at >= #{from}
          AND ual.created_at < #{to}
          AND lower(r.role_name) = 'student'
        ORDER BY ual.created_at DESC
        LIMIT #{size} OFFSET #{offset}
    """)
    @Results(id = "AllStudentTypeBetweenMapper", value = {
            @Result(property = "userActivityLogId", column = "user_activity_log_id"),
            @Result(property = "actionType",       column = "action_type"),
            @Result(property = "metadata",         column = "metadata"),
            @Result(property = "createdAt",        column = "created_at"),
            @Result(property = "userId",           column = "user_id")
    })
    List<UserActivityLog> findAllStudentsByTypeBetween(@Param("type") String type,
                                                       @Param("from") Instant from,
                                                       @Param("to") Instant to,
                                                       @Param("offset") int offset,
                                                       @Param("size") int size);

    @Select("""
        SELECT ual.user_activity_log_id,
               ual.action_type::text AS action_type,
               ual.metadata::text    AS metadata,
               ual.created_at,
               ual.user_id
        FROM user_activity_logs ual
        JOIN users u ON u.user_id = ual.user_id
        JOIN roles r ON r.role_id = u.role_id
        WHERE ual.created_at >= #{from}
          AND ual.created_at < #{to}
          AND lower(r.role_name) = 'student'
        ORDER BY ual.created_at DESC
        LIMIT #{size} OFFSET #{offset}
    """)
    @Results(id = "AllStudentsBetweenMapper", value = {
            @Result(property = "userActivityLogId", column = "user_activity_log_id"),
            @Result(property = "actionType",       column = "action_type"),
            @Result(property = "metadata",         column = "metadata"),
            @Result(property = "createdAt",        column = "created_at"),
            @Result(property = "userId",           column = "user_id")
    })
    List<UserActivityLog> findAllStudentsBetween(@Param("from") Instant from,
                                                  @Param("to") Instant to,
                                                  @Param("offset") int offset,
                                                  @Param("size") int size);

    @Select("""
        SELECT ual.action_type::text AS action_type,
               COUNT(*) AS count
        FROM user_activity_logs ual
        JOIN users u ON u.user_id = ual.user_id
        JOIN roles r ON r.role_id = u.role_id
        WHERE ual.created_at >= #{from}
          AND lower(r.role_name) = 'student'
        GROUP BY ual.action_type
    """)
    List<Map<String, Object>> summaryAllStudentsByType(@Param("from") Instant from);
}
