package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.request.AssessmentRequest;
import org.hrdroom.hrdroombackend.model.response.AssessmentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AssessmentMapper {

    AssessmentResponse toResponse(Assessment assessment);

    List<AssessmentResponse> toResponseList(List<Assessment> assessments);

    Assessment toEntity(AssessmentRequest request);
}
