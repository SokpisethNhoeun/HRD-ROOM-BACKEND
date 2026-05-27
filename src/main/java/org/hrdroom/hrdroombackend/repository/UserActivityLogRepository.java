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
        SELECT user_activity_log_id,
               action_type::text AS action_type,
               metadata::text    AS metadata,
               created_at,
               user_id
        FROM user_activity_logs
        WHERE user_id = #{userId}
        ORDER BY created_at DESC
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
        SELECT user_activity_log_id,
               action_type::text AS action_type,
               metadata::text    AS metadata,
               created_at,
               user_id
        FROM user_activity_logs
        WHERE user_activity_log_id = #{id}
    """)
    UserActivityLog findById(@Param("id") UUID id);

    @Select("""
        SELECT user_activity_log_id,
               action_type::text AS action_type,
               metadata::text    AS metadata,
               created_at,
               user_id
        FROM user_activity_logs
        WHERE user_id = #{userId}
          AND action_type = #{type}::activity_action_type_enum
          AND created_at >= #{from}
          AND created_at < #{to}
        ORDER BY created_at DESC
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
        SELECT user_activity_log_id,
               action_type::text AS action_type,
               metadata::text    AS metadata,
               created_at,
               user_id
        FROM user_activity_logs
        WHERE user_id = #{userId}
          AND created_at >= #{from}
          AND created_at < #{to}
        ORDER BY created_at DESC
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
        SELECT action_type::text AS action_type,
               COUNT(*) AS count
        FROM user_activity_logs
        WHERE user_id = #{userId}
          AND created_at >= #{from}
        GROUP BY action_type
    """)
    List<Map<String, Object>> summaryByType(@Param("userId") UUID userId,
                                            @Param("from") Instant from);
}
