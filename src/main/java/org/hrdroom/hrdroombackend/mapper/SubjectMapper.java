package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.entity.Subject;
import org.hrdroom.hrdroombackend.model.request.SubjectRequest;
import org.hrdroom.hrdroombackend.model.response.SubjectResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SubjectMapper {
    SubjectResponse toResponse(Subject subject);
    List<SubjectResponse> toListResponse(List<Subject> subjects);

    Subject toEntity(SubjectRequest subjectRequest);
}
