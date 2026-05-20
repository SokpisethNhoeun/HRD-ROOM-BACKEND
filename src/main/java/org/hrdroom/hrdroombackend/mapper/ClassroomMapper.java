package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.response.ClassroomProfileResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClassroomMapper {
    List<ClassroomProfileResponse> toClassroomProfileResponseList(List<Classroom> classrooms);
    ClassroomProfileResponse toClassroomProfileResponse(Classroom classroom);
}
