package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.EventCategory;

import java.util.List;
import java.util.UUID;

@Mapper
public interface EventCategoryRepository {

    @Select("""
        INSERT INTO event_categories (name, color_code, user_id)
        VALUES (#{name}, #{colorCode}, #{userId})
        RETURNING *;
    """)
    @Results(id = "EventCategoryMap", value = {
        @Result(property = "categoryId", column = "category_id"),
        @Result(property = "colorCode", column = "color_code"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    EventCategory insert(EventCategory category);

    @Select("SELECT * FROM event_categories WHERE category_id = #{categoryId} AND is_deleted = false")
    @ResultMap("EventCategoryMap")
    EventCategory findById(UUID categoryId);

    @Select("SELECT * FROM event_categories WHERE user_id = #{userId} AND is_deleted = false ORDER BY name ASC")
    @ResultMap("EventCategoryMap")
    List<EventCategory> findByUserId(UUID userId);

    @Update("""
        UPDATE event_categories SET
            name = #{name},
            color_code = #{colorCode},
            updated_at = CURRENT_TIMESTAMP
        WHERE category_id = #{categoryId} AND is_deleted = false
    """)
    void update(EventCategory category);

    @Delete("UPDATE event_categories SET is_deleted = true WHERE category_id = #{categoryId}")
    void delete(UUID categoryId);
}
