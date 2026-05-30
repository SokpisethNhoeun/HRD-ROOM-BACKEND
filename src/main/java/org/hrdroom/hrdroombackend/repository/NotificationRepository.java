package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.Notification;
import org.hrdroom.hrdroombackend.model.entity.UserNotification;
import org.hrdroom.hrdroombackend.model.response.NotificationResponse;

import java.util.List;
import java.util.UUID;

@Mapper
public interface NotificationRepository {

    @Insert("""
        INSERT INTO notifications (notification_id, title, content, type, created_at)
        VALUES (#{notificationId}::uuid, #{title}, #{content}, #{type}::notification_type_enum, CURRENT_TIMESTAMP)
    """)
    void insertNotification(Notification notification);

    @Insert("""
        INSERT INTO user_notifications (user_notification_id, user_id, notification_id, is_read, created_at)
        VALUES (gen_random_uuid(), #{userId}::uuid, #{notificationId}::uuid, false, CURRENT_TIMESTAMP)
    """)
    void insertUserNotification(@Param("userId") UUID userId, @Param("notificationId") UUID notificationId);

    @Select("""
        SELECT n.notification_id, n.title, n.content, n.type, un.is_read, n.created_at
        FROM notifications n
        JOIN user_notifications un ON n.notification_id = un.notification_id
        WHERE un.user_id = #{userId}
        ORDER BY n.created_at DESC
    """)
    @Results({
        @Result(property = "notificationId", column = "notification_id"),
        @Result(property = "title", column = "title"),
        @Result(property = "content", column = "content"),
        @Result(property = "type", column = "type"),
        @Result(property = "isRead", column = "is_read"),
        @Result(property = "createdAt", column = "created_at")
    })
    List<NotificationResponse> findNotificationsByUserId(UUID userId);

    @Update("""
        UPDATE user_notifications
        SET is_read = true, read_at = CURRENT_TIMESTAMP
        WHERE user_id = #{userId} AND notification_id = #{notificationId}
    """)
    void markAsRead(@Param("userId") UUID userId, @Param("notificationId") UUID notificationId);

    @Update("""
        UPDATE user_notifications
        SET is_read = true, read_at = CURRENT_TIMESTAMP
        WHERE user_id = #{userId} AND is_read = false
    """)
    void markAllAsRead(UUID userId);

    @Select("""
        SELECT COUNT(*)
        FROM user_notifications
        WHERE user_id = #{userId} AND is_read = false
    """)
    long countUnreadNotifications(UUID userId);
    
    @Delete("""
        DELETE FROM user_notifications
        WHERE user_id = #{userId} AND notification_id = #{notificationId}
    """)
    void deleteUserNotification(@Param("userId") UUID userId, @Param("notificationId") UUID notificationId);
}
