package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.AssessmentResource;

import java.util.List;
import java.util.UUID;

@Mapper
public interface AssessmentResourceRepository {

    @Insert("""
        INSERT INTO assessment_resources (file_name, resources_url, mime_type, file_size_bytes, resource_type, assessment_id)
        VALUES (#{fileName}, #{resourceUrl}, #{mimeType}, #{fileSize}, #{resourceType}::resource_type_enum, #{assessmentId})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "assessmentResourceId", keyColumn = "assessment_resource_id")
    void insert(AssessmentResource resource);

    @Select("SELECT * FROM assessment_resources WHERE assessment_id = #{assessmentId}")
    @Results(id = "AssessmentResourceMap", value = {
            @Result(property = "assessmentResourceId", column = "assessment_resource_id"),
            @Result(property = "resourceUrl", column = "resources_url"),
            @Result(property = "fileSize", column = "file_size_bytes"),
            @Result(property = "resourceType", column = "resource_type"),
            @Result(property = "assessmentId", column = "assessment_id")
    })
    List<AssessmentResource> findByAssessmentId(UUID assessmentId);

    @Delete("DELETE FROM assessment_resources WHERE assessment_resource_id = #{id}")
    void delete(UUID id);

    @Delete("DELETE FROM assessment_resources WHERE assessment_id = #{assessmentId}")
    void deleteByAssessmentId(UUID assessmentId);
}
