package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.hrdroom.hrdroombackend.model.entity.Subject;
import org.hrdroom.hrdroombackend.model.enumeration.subject.SubjectSortBy;
import org.hrdroom.hrdroombackend.model.response.SubjectResponse;

import java.util.List;
import java.util.UUID;

@Mapper
public interface SubjectRepository {

    @Select("SELECT * FROM subjects WHERE subject_id = #{subjectId} AND is_deleted = false")
    Subject findById(UUID subjectId);

    @Select("SELECT * FROM subjects WHERE is_deleted = false ORDER BY ${sort.value} LIMIT #{size} OFFSET #{page}")
    List<SubjectResponse> findAll(Integer page, Integer size,@Param("sort") SubjectSortBy sortBy);

    @Select("INSERT INTO subjects (subject_name, description) VALUES (#{subjectName}, #{description}) RETURNING *")
    Subject save(Subject subject);

    @Select("UPDATE subjects SET subject_name = #{subjectName}, description = #{description}, updated_at = CURRENT_TIMESTAMP WHERE subject_id = #{subjectId} AND is_deleted = false RETURNING *")
    Subject update(Subject subject);

    @Select("UPDATE subjects SET is_deleted = true, updated_at = CURRENT_TIMESTAMP WHERE subject_id = #{subjectId} AND is_deleted = false RETURNING *")
    Subject delete(UUID subjectId);
}