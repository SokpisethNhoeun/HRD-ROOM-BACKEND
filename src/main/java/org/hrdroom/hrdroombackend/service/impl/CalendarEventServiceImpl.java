package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.mapper.CalendarEventMapper;
import org.hrdroom.hrdroombackend.model.entity.CalendarEvent;
import org.hrdroom.hrdroombackend.model.entity.EventCategory;
import org.hrdroom.hrdroombackend.model.enumeration.calendarEvent.CalendarEventTimelines;
import org.hrdroom.hrdroombackend.model.request.CalendarEventRequest;
import org.hrdroom.hrdroombackend.model.response.CalendarEventResponse;
import org.hrdroom.hrdroombackend.model.response.ClassroomProfileResponse;
import org.hrdroom.hrdroombackend.model.response.EventCategoryResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.CalendarEventRepository;
import org.hrdroom.hrdroombackend.repository.AssessmentAssignRepository;
import org.hrdroom.hrdroombackend.repository.EventCategoryRepository;
import org.hrdroom.hrdroombackend.service.CalendarEventService;
import org.hrdroom.hrdroombackend.service.ClassroomService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalField;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CalendarEventServiceImpl implements CalendarEventService {

    private final CalendarEventRepository calendarEventRepository;
    private final CalendarEventMapper calendarEventMapper;
    private final UserAuthenticated userAuthenticated;
    private final ClassroomService classroomService;
    private final AssessmentAssignRepository assessmentAssignRepository;
    private final EventCategoryRepository eventCategoryRepository;

    @Transactional
    @Override
    @CacheEvict(value = "calendarEvents", allEntries = true)
    public CalendarEventResponse createEvent(CalendarEventRequest request) {
        UserResponse currentUser = userAuthenticated.getCurrentUser();
        CalendarEvent event = calendarEventMapper.toEntity(request);
        event.setUserId(currentUser.getUserId());
        
        CalendarEvent inserted = calendarEventRepository.insert(event);
        return enrichWithCategory(calendarEventMapper.toResponse(inserted));
    }

    @Override
    @Cacheable(value = "calendarEvent", key = "#eventId", unless = "#result == null")
    public CalendarEventResponse getEventById(UUID eventId) {
        CalendarEvent event = calendarEventRepository.findById(eventId);
        if (event == null) {
            throw new ResourceNotFoundException("Calendar event not found with id: " + eventId);
        }
        return enrichWithCategory(calendarEventMapper.toResponse(event));
    }

    @Override
    public CalendarEventResponse getEventByAssessmentId(UUID assessmentId) {
        CalendarEvent event = calendarEventRepository.findByAssessmentId(assessmentId);

        UserResponse currentUser = userAuthenticated.getCurrentUser();

        if(!event.getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("You are not allowed to view this calendar event.");
        }

        return event != null ? enrichWithCategory(calendarEventMapper.toResponse(event)) : null;
    }

    @Override
    @Cacheable(value = "calendarEvents", key = "@userAuthenticated.currentUser.userId", unless = "#result == null")
    public List<CalendarEventResponse> getMyEvents() {
        UserResponse currentUser = userAuthenticated.getCurrentUser();
        List<CalendarEvent> events = calendarEventRepository.findByUserId(currentUser.getUserId());
        return events.stream()
                .map(calendarEventMapper::toResponse)
                .map(this::enrichWithCategory)
                .toList();
    }

    @Override
    @Cacheable(value = "calendarEvents", key = "@userAuthenticated.currentUser.userId + '-' + #className + '-' + #timelines", unless = "#result == null")
    public List<CalendarEventResponse> getMyEvents(String className, CalendarEventTimelines timelines) {
        UserResponse currentUser = userAuthenticated.getCurrentUser();
        List<CalendarEvent> events = calendarEventRepository.findByUserId(currentUser.getUserId());

        ZonedDateTime now = ZonedDateTime.now(ZoneId.systemDefault());
        
        UUID classroomId = null;
        if (className != null && !className.isBlank()) {
            classroomId = classroomService.getClassrooms().stream()
                    .filter(c -> className.equalsIgnoreCase(c.getClassName()))
                    .map(ClassroomProfileResponse::getClassroomId)
                    .findFirst()
                    .orElse(null);

            log.info("Classroom id {} found", classroomId);
            if (classroomId == null) {
                return List.of();
            }
        }

        final UUID finalClassroomId = classroomId;

        List<CalendarEventResponse> responses = events.stream()
                .filter(event -> {
                    if (timelines != null) {
                        ZonedDateTime eventStart = event.getStartAt().atZone(ZoneId.systemDefault());
                        switch (timelines) {
                            case DAY:
                                if (!eventStart.toLocalDate().isEqual(now.toLocalDate())) return false;
                                break;
                            case WEEK:
                                TemporalField woy = WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear();
                                if (eventStart.getYear() != now.getYear() || eventStart.get(woy) != now.get(woy)) return false;
                                break;
                            case MONTH:
                                if (eventStart.getYear() != now.getYear() || eventStart.getMonth() != now.getMonth()) return false;
                                break;
                        }
                    }

                    // Classroom filtering
                    if (finalClassroomId != null) {
                        if (event.getAssessmentId() == null) {
                            return true; // Personal event
                        }
                        return assessmentAssignRepository.existsByClassroomIdAndAssessmentId(finalClassroomId, event.getAssessmentId());
                    }

                    return true;
                })
                .map(calendarEventMapper::toResponse)
                .map(this::enrichWithCategory)
                .toList();

        return responses;
    }

    @Transactional
    @Override
    @Caching(evict = {
            @CacheEvict(value = "calendarEvents", allEntries = true),
            @CacheEvict(value = "calendarEvent", key = "#eventId")
    })
    public CalendarEventResponse updateEvent(UUID eventId, CalendarEventRequest request) {
        CalendarEvent existingEvent = calendarEventRepository.findById(eventId);
        if (existingEvent == null) {
            throw new ResourceNotFoundException("Calendar event not found with id: " + eventId);
        }

        UserResponse currentUser = userAuthenticated.getCurrentUser();
        if (!existingEvent.getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("You do not have permission to update this event");
        }

        CalendarEvent updateData = calendarEventMapper.toEntity(request);
        updateData.setCalendarEventId(eventId);
        updateData.setUserId(existingEvent.getUserId());
        
        calendarEventRepository.update(updateData);
        
        return enrichWithCategory(calendarEventMapper.toResponse(updateData));
    }

    @Transactional
    @Override
    @Caching(evict = {
            @CacheEvict(value = "calendarEvents", allEntries = true),
            @CacheEvict(value = "calendarEvent", key = "#eventId")
    })
    public void deleteEvent(UUID eventId) {
        CalendarEvent event = calendarEventRepository.findById(eventId);
        if (event == null) {
            throw new ResourceNotFoundException("Calendar event not found with id: " + eventId);
        }

        UserResponse currentUser = userAuthenticated.getCurrentUser();
        if (!event.getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("You do not have permission to delete this event");
        }

        calendarEventRepository.delete(eventId);
    }

    private CalendarEventResponse enrichWithCategory(CalendarEventResponse response) {
        CalendarEvent event = calendarEventRepository.findById(response.getCalendarEventId());
        if (event != null && event.getCategoryId() != null) {
            EventCategory category = eventCategoryRepository.findById(event.getCategoryId());
            if (category != null) {
                response.setCategory(EventCategoryResponse.builder()
                        .categoryId(category.getCategoryId())
                        .name(category.getName())
                        .build());
            }
        }else{
            response.setCategory(EventCategoryResponse.builder()
                    .name("ASSESSMENT")
                    .build());
        }
        return response;
    }
}
