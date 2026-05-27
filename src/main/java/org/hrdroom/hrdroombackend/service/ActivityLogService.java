package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.enumeration.UserActivityLogActionType;
import org.hrdroom.hrdroombackend.model.request.ActivityLogCreateRequest;
import org.hrdroom.hrdroombackend.model.response.ActivityLogResponse;
import org.hrdroom.hrdroombackend.model.response.ActivityLogSummaryResponse;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ActivityLogService {
    List<ActivityLogResponse> getMyActivityLogs(int limit);
    List<ActivityLogResponse> getActivityLogs(UUID userId, int limit);
    ActivityLogResponse createMyActivityLog(ActivityLogCreateRequest request);

    List<ActivityLogResponse> filterActivityLogs(UserActivityLogActionType type,
                                                 Instant from,
                                                 Instant to,
                                                 int page,
                                                 int size);

    ActivityLogResponse getActivityLogById(UUID id);

    void deleteActivityLog(UUID id);

    ActivityLogSummaryResponse summary(String range);
}
