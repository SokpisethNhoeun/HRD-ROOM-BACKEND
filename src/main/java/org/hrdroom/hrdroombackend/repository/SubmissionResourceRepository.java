package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.hrdroom.hrdroombackend.model.entity.SubmissionResource;

import java.util.List;
import java.util.UUID;

@Mapper
public interface SubmissionResourceRepository {

    @Select("""
      INSERT INTO submission_resources(file_name, resource_url, mime_type, uploaded_at, submission_id) 
      VALUES (#{fileName}, #{resourceUrl}, #{mimeType}, #{uploadedAt}, #{submissionId})
    """)
    SubmissionResource save(SubmissionResource submissionResource);

    @Select("SELECT * FROM submission_resources WHERE submission_id = #{submissionId}")
    List<SubmissionResource> findAllBySubmissionId(UUID submissionId);
}
