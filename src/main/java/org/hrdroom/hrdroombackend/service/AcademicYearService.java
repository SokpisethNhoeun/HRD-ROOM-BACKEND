package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.entity.AcademicYear;

import java.util.UUID;

public interface AcademicYearService {
    AcademicYear getActiveAcademicYear();
    AcademicYear getAcademicYearId(UUID uuid);
}
