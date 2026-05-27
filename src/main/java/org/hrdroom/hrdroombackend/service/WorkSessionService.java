package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.request.WorkSessionRequest;
import org.hrdroom.hrdroombackend.model.response.WorkSessionResponse;

import java.util.List;
import java.util.UUID;

public interface WorkSessionService {
    List<WorkSessionResponse> getMyWorkSessions(UUID assessmentId);
    List<WorkSessionResponse> getWorkSessionsByAssessment(UUID assessmentId);
    void deleteWorkSession(UUID workSessionId);
    WorkSessionResponse endLogWorkSession(WorkSessionRequest workSessionRequest);
    WorkSessionResponse startLogWorkSession(WorkSessionRequest workSessionRequest);
}
