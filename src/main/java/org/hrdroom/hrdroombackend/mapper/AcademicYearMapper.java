package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.entity.AcademicYear;
import org.hrdroom.hrdroombackend.model.response.ActiveAcademicYearResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AcademicYearMapper {
    AcademicYear toAcademicYear(ActiveAcademicYearResponse activeAcademicYearResponse);
    ActiveAcademicYearResponse ToActiveAcademicYearResponse(AcademicYear academicYear);
}
