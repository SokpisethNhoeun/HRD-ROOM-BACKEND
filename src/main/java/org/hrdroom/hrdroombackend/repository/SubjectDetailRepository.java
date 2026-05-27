package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.response.SubjectResponse;

import java.util.List;
import java.util.UUID;

@Mapper
public interface SubjectDetailRepository {

    @Results(id = "subjectResponseMap", value = {
            @Result(property = "subjectId", column = "subject_id"),
            @Result(property = "subjectName", column = "subject_name"),
            @Result(property = "description", column = "description")
    })
    @Select("""
            SELECT s.subject_id, s.subject_name, s.description
            FROM subjects s
            JOIN subject_details sd ON s.subject_id = sd.subject_id
            WHERE sd.user_id = #{teacherId} AND s.is_deleted = false
            """)
    List<SubjectResponse> findSubjectsByTeacherId(@Param("teacherId") UUID teacherId);

    @Insert("INSERT INTO subject_details (subject_id, user_id) VALUES (#{subjectId}, #{teacherId})")
    void assignSubjectToTeacher(UUID subjectId, UUID teacherId);

    @Delete("DELETE FROM subject_details WHERE subject_id = #{subjectId} AND user_id = #{teacherId}")
    void unassignSubjectFromTeacher(UUID subjectId, UUID teacherId);

    @Select("SELECT EXISTS(SELECT 1 FROM subject_details WHERE subject_id = #{subjectId} AND user_id = #{teacherId})")
    boolean existsAssignment(UUID subjectId, UUID teacherId);
}
