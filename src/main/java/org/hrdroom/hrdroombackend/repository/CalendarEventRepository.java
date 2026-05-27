package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.CalendarEvent;
import org.hrdroom.hrdroombackend.model.enumeration.calendarEvent.CalendarEventTimelines;

import java.util.List;
import java.util.UUID;

@Mapper
public interface CalendarEventRepository {

    @Select("""
        INSERT INTO calendar_events (title, description, start_at, end_at, user_id, assessment_id, category_id)
        VALUES (#{title}, #{description}, #{startAt}, #{endAt}, #{userId}, #{assessmentId}, #{categoryId})
        RETURNING *;
    """)
    @Results(id = "CalendarEventMap", value = {
        @Result(property = "calendarEventId", column = "calendar_event_id"),
        @Result(property = "startAt", column = "start_at"),
        @Result(property = "endAt", column = "end_at"),
        @Result(property = "updatedAt", column = "updated_at"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "assessmentId", column = "assessment_id"),
        @Result(property = "categoryId", column = "category_id")
    })
    CalendarEvent insert(CalendarEvent calendarEvent);

    @Select("SELECT * FROM calendar_events WHERE is_deleted = false AND calendar_event_id = #{calendarEventId}")
    @ResultMap("CalendarEventMap")
    CalendarEvent findById(UUID calendarEventId);

    @Select("SELECT * FROM calendar_events WHERE user_id = #{userId} AND is_deleted = false ORDER BY start_at ASC")
    @ResultMap("CalendarEventMap")
    List<CalendarEvent> findByUserId(UUID userId);

    @Update("""
        UPDATE calendar_events SET
            title = #{title},
            description = #{description},
            start_at = #{startAt},
            end_at = #{endAt},
            assessment_id = #{assessmentId},
            category_id = #{categoryId},
            updated_at = CURRENT_TIMESTAMP
        WHERE calendar_event_id = #{calendarEventId}
    """)
    void update(CalendarEvent calendarEvent);

    @Update("UPDATE calendar_events SET is_deleted = true WHERE calendar_event_id = #{calendarEventId}")
    void delete(UUID calendarEventId);

    @Select("SELECT * FROM calendar_events WHERE assessment_id = #{assessmentId} AND is_deleted = false")
    @ResultMap("CalendarEventMap")
    CalendarEvent findByAssessmentId(UUID assessmentId);
}
