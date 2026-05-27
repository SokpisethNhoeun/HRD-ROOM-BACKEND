package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.AssessmentAssign;
import org.hrdroom.hrdroombackend.model.request.AssessmentAssignRequest;
import org.hrdroom.hrdroombackend.model.request.AssessmentRequest;
import org.hrdroom.hrdroombackend.model.response.AssessmentAssignResponse;
import org.hrdroom.hrdroombackend.model.response.AssessmentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {SubjectMapper.class})
public interface AssessmentMapper {

    AssessmentResponse toResponse(Assessment assessment);

    List<AssessmentResponse> toResponseList(List<Assessment> assessments);

    @Mapping(target = "assessmentId", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "userId", ignore = true)
    Assessment toEntity(AssessmentRequest request);

    AssessmentAssignResponse toAssignResponse(AssessmentAssign assessmentAssign);

    List<AssessmentAssignResponse> toAssignResponseList(List<AssessmentAssign> assessmentAssigns);

    @Mapping(target = "assessmentAssignId", ignore = true)
    @Mapping(target = "assignedAt", ignore = true)
    @Mapping(target = "classroomId", ignore = true)
    AssessmentAssign toAssignEntity(AssessmentAssignRequest request);
}
