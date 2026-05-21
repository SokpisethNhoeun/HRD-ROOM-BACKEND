package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.hrdroom.hrdroombackend.model.entity.UserActivityLog;

import java.util.List;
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
}
