package org.hrdroom.hrdroombackend.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.UserActivityLog;
import org.hrdroom.hrdroombackend.model.enumeration.UserActivityLogActionType;
import org.hrdroom.hrdroombackend.model.enumeration.UserRole;
import org.hrdroom.hrdroombackend.model.request.ActivityLogCreateRequest;
import org.hrdroom.hrdroombackend.model.response.ActivityLogResponse;
import org.hrdroom.hrdroombackend.model.response.ActivityLogSummaryResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.UserActivityLogRepository;
import org.hrdroom.hrdroombackend.service.ActivityLogService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityLogServiceImpl implements ActivityLogService {

    private static final int DEFAULT_LIMIT = 5;
    private static final int MAX_LIMIT = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final UserActivityLogRepository userActivityLogRepository;
    private final UserAuthenticated userAuthenticated;
    private final ObjectMapper objectMapper;

    @Override
    @Cacheable(value = "activityLogs", key = "@userAuthenticated.currentUser.userId + '-' + #limit", unless = "#result == null")
    public List<ActivityLogResponse> getMyActivityLogs(int limit) {
        UserResponse me = userAuthenticated.getCurrentUser();
        return getActivityLogs(me.getUserId(), limit);
    }

    @Override
    @Cacheable(value = "activityLogs", key = "#userId + '-' + #limit", unless = "#result == null")
    public List<ActivityLogResponse> getActivityLogs(UUID userId, int limit) {
        int normalized = normalizeLimit(limit);
        List<UserActivityLog> logs = userActivityLogRepository.findLatestByUserId(userId, normalized);
        List<ActivityLogResponse> out = new ArrayList<>(logs.size());
        for (UserActivityLog log : logs) {
            UserActivityLogActionType type = mapSqlActionType(log.getActionType());
            Map<String, Object> meta = parseMetadata(log.getMetadata());
            out.add(toResponse(log.getUserActivityLogId(), type, meta, log.getCreatedAt()));
        }
        return out;
    }

    @Override
    @CacheEvict(value = "activityLogs", allEntries = true)
    public ActivityLogResponse createMyActivityLog(ActivityLogCreateRequest request) {
        UserResponse me = userAuthenticated.getCurrentUser();
        if (!UserRole.STUDENT.getValue().equalsIgnoreCase(me.getRole())) {
            throw new ForbiddenAccessException("Only students can create activity logs");
        }

        Map<String, Object> metadata = request.getMetadata() == null ? Map.of() : request.getMetadata();

        UserActivityLog entity = new UserActivityLog();
        entity.setActionType(toSqlActionType(request.getType()));
        entity.setMetadata(serializeMetadata(metadata));
        entity.setUserId(me.getUserId());

        userActivityLogRepository.insert(entity);

        return toResponse(entity.getUserActivityLogId(), request.getType(), metadata, entity.getCreatedAt());
    }

    @Override
    public List<ActivityLogResponse> filterActivityLogs(UserActivityLogActionType type,
                                                        Instant from,
                                                        Instant to,
                                                        int page,
                                                        int size) {
        UserResponse me = userAuthenticated.getCurrentUser();
        int normalizedSize = normalizePageSize(size);
        long offsetLong = (long) (Math.max(page, 1) - 1) * normalizedSize;
        int offset = offsetLong > Integer.MAX_VALUE ? 0 : (int) offsetLong;

        Instant safeTo = to != null ? to : Instant.now();
        Instant safeFrom = from != null ? from : safeTo.minus(30, ChronoUnit.DAYS);
        if (!safeFrom.isBefore(safeTo)) {
            throw new BadRequestException("'from' must be before 'to'");
        }

        List<UserActivityLog> logs;
        if (type != null) {
            logs = userActivityLogRepository.findByUserAndTypeBetween(
                    me.getUserId(), toSqlActionType(type), safeFrom, safeTo, offset, normalizedSize);
        } else {
            logs = userActivityLogRepository.findByUserBetween(
                    me.getUserId(), safeFrom, safeTo, offset, normalizedSize);
        }
        return toResponses(logs);
    }

    @Override
    @Cacheable(value = "activityLog", key = "#id", unless = "#result == null")
    public ActivityLogResponse getActivityLogById(UUID id) {
        UserActivityLog log = userActivityLogRepository.findById(id);
        if (log == null) {
            throw new ResourceNotFoundException("Activity log not found");
        }
        UserResponse me = userAuthenticated.getCurrentUser();
        if (!log.getUserId().equals(me.getUserId())) {
            throw new ResourceNotFoundException("Activity log not found");
        }
        UserActivityLogActionType type = mapSqlActionType(log.getActionType());
        Map<String, Object> meta = parseMetadata(log.getMetadata());
        return toResponse(log.getUserActivityLogId(), type, meta, log.getCreatedAt());
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "activityLogs", allEntries = true),
            @CacheEvict(value = "activityLog", key = "#id")
    })
    public void deleteActivityLog(UUID id) {
        UserActivityLog log = userActivityLogRepository.findById(id);
        if (log == null) {
            throw new ResourceNotFoundException("Activity log not found");
        }
        userActivityLogRepository.deleteById(id);
    }

    @Override
    @Cacheable(value = "activityLogSummary", key = "@userAuthenticated.currentUser.userId + '-' + #range", unless = "#result == null")
    public ActivityLogSummaryResponse summary(String range) {
        UserResponse me = userAuthenticated.getCurrentUser();
        Instant to = Instant.now();
        Instant from = to.minus(parseRange(range));

        List<Map<String, Object>> rows = userActivityLogRepository.summaryByType(me.getUserId(), from);

        Map<UserActivityLogActionType, Long> counts = new EnumMap<>(UserActivityLogActionType.class);
        long total = 0;
        for (Map<String, Object> row : rows) {
            String sqlType = (String) row.get("action_type");
            UserActivityLogActionType type = mapSqlActionType(sqlType);
            long count = ((Number) row.get("count")).longValue();
            if (type != null) {
                counts.merge(type, count, Long::sum);
            }
            total += count;
        }
        return ActivityLogSummaryResponse.builder()
                .from(from)
                .to(to)
                .totalCount(total)
                .countsByType(counts)
                .build();
    }

    private List<ActivityLogResponse> toResponses(List<UserActivityLog> logs) {
        List<ActivityLogResponse> out = new ArrayList<>(logs.size());
        for (UserActivityLog log : logs) {
            UserActivityLogActionType type = mapSqlActionType(log.getActionType());
            Map<String, Object> meta = parseMetadata(log.getMetadata());
            out.add(toResponse(log.getUserActivityLogId(), type, meta, log.getCreatedAt()));
        }
        return out;
    }

    private int normalizePageSize(int size) {
        if (size <= 0) return DEFAULT_PAGE_SIZE;
        return Math.min(size, MAX_PAGE_SIZE);
    }

    private Duration parseRange(String range) {
        if (range == null || range.isBlank()) return Duration.ofDays(7);
        String r = range.trim().toLowerCase();
        try {
            char unit = r.charAt(r.length() - 1);
            long amount = Long.parseLong(r.substring(0, r.length() - 1));
            return switch (unit) {
                case 'd' -> Duration.ofDays(amount);
                case 'h' -> Duration.ofHours(amount);
                case 'w' -> Duration.ofDays(amount * 7);
                default -> throw new BadRequestException("Invalid range unit: use d, h, or w");
            };
        } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
            throw new BadRequestException("Invalid range format. Examples: 7d, 24h, 2w");
        }
    }

    private ActivityLogResponse toResponse(UUID id,
                                           UserActivityLogActionType type,
                                           Map<String, Object> metadata,
                                           java.time.Instant createdAt) {
        String roomTitle = metadata.get("roomTitle") instanceof String s ? s : null;
        String assessmentTitle = metadata.get("assessmentTitle") instanceof String s ? s : null;
        String message = buildActivityMessage(type, roomTitle, assessmentTitle);
        return new ActivityLogResponse(id, type, message, createdAt);
    }

    private String serializeMetadata(Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) {
            return "{}";
        }
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid metadata: " + e.getOriginalMessage(), e);
        }
    }

    private String toSqlActionType(UserActivityLogActionType type) {
        return switch (type) {
            case SUBMIT_TASK -> "SUBMIT_ASSESSMENT";
            case START_TASK_SESSION -> "START_ASSESSMENT_SESSION";
            case END_TASK_SESSION -> "END_ASSESSMENT_SESSION";
            case JOIN_MEETING -> "JOIN_MEETING";
            case LEAVE_MEETING -> "LEAVE_MEETING";
        };
    }

    private int normalizeLimit(int limit) {
        if (limit <= 0) return DEFAULT_LIMIT;
        return Math.min(limit, MAX_LIMIT);
    }

    private String buildActivityMessage(UserActivityLogActionType type, String roomTitle, String assessmentTitle) {
        if (type == null) return "";
        return switch (type) {
            case JOIN_MEETING -> "You have joined " + Optional.ofNullable(roomTitle).orElse("a meeting") + " room";
            case LEAVE_MEETING -> "You have left " + Optional.ofNullable(roomTitle).orElse("a meeting") + " room";
            case SUBMIT_TASK -> "You submitted " + Optional.ofNullable(assessmentTitle).orElse("a task");
            case START_TASK_SESSION -> "You started a work session on " + Optional.ofNullable(assessmentTitle).orElse("a task");
            case END_TASK_SESSION -> "You ended a work session on " + Optional.ofNullable(assessmentTitle).orElse("a task");
        };
    }

    private Map<String, Object> parseMetadata(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.warn("Failed to parse activity log metadata: {}", e.getMessage());
            return Map.of();
        }
    }

    private UserActivityLogActionType mapSqlActionType(String sqlValue) {
        if (sqlValue == null) return null;
        return switch (sqlValue) {
            case "SUBMIT_ASSESSMENT" -> UserActivityLogActionType.SUBMIT_TASK;
            case "START_ASSESSMENT_SESSION" -> UserActivityLogActionType.START_TASK_SESSION;
            case "END_ASSESSMENT_SESSION" -> UserActivityLogActionType.END_TASK_SESSION;
            case "JOIN_MEETING" -> UserActivityLogActionType.JOIN_MEETING;
            case "LEAVE_MEETING" -> UserActivityLogActionType.LEAVE_MEETING;
            default -> null;
        };
    }
}
