package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.entity.Grade;
import org.hrdroom.hrdroombackend.model.response.GradeResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GradeMapper {
    @Mapping(target = "graderName", ignore = true)
    GradeResponse toResponse(Grade grade);
}
