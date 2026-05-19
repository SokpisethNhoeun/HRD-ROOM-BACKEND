package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.entity.Classroom;

import java.util.List;
import java.util.UUID;

public interface ClassroomService {
    List<Classroom> getClassrooms();
    Classroom getClassroomById(UUID id);

}
