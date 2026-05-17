package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.entity.Submission;
import org.hrdroom.hrdroombackend.model.request.SubmissionRequest;
import org.hrdroom.hrdroombackend.model.response.SubmissionResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SubmissionMapper {
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "assessment", ignore = true)
    Submission toEntity(SubmissionRequest request);

    @Mapping(target = "submissionResources",  ignore = true)
    SubmissionResponse toResponse(Submission submission);

    @Mapping(target = "submissionResources",  ignore = true)
    List<SubmissionResponse> toResponseList(List<Submission> submissions);
}
