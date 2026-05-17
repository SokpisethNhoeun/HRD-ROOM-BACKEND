package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.SubmissionResource;

import java.util.List;
import java.util.UUID;

@Mapper
public interface SubmissionResourceRepository {

    @Results(id = "submissionResource", value = {
            @Result(property = "fileSize", column = "file_size_bytes")
    })
    @Select("""
      INSERT INTO submission_resources(file_name, resource_url, mime_type, uploaded_at, submission_id,file_size_bytes) 
      VALUES (#{fileName}, #{resourceUrl}, #{mimeType}, #{uploadedAt}, #{submissionId}, #{fileSize})
    """)
    SubmissionResource save(SubmissionResource submissionResource);

    @ResultMap("submissionResource")
    @Select("SELECT * FROM submission_resources WHERE submission_id = #{submissionId}")
    List<SubmissionResource> findAllBySubmissionId(UUID submissionId);
}
