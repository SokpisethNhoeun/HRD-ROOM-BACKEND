package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.request.ActivityLogCreateRequest;
import org.hrdroom.hrdroombackend.model.response.ActivityLogResponse;

import java.util.List;
import java.util.UUID;

public interface ActivityLogService {
    List<ActivityLogResponse> getMyActivityLogs(int limit);
    List<ActivityLogResponse> getActivityLogs(UUID userId, int limit);
    ActivityLogResponse createMyActivityLog(ActivityLogCreateRequest request);
}
