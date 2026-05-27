package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.enumeration.calendarEvent.CalendarEventTimelines;
import org.hrdroom.hrdroombackend.model.request.CalendarEventRequest;
import org.hrdroom.hrdroombackend.model.response.CalendarEventResponse;

import java.util.List;
import java.util.UUID;

public interface CalendarEventService {
    CalendarEventResponse createEvent(CalendarEventRequest request);
    CalendarEventResponse getEventById(UUID eventId);

    CalendarEventResponse getEventByAssessmentId(UUID assessmentId);
    List<CalendarEventResponse> getMyEvents();
    List<CalendarEventResponse> getMyEvents(String className, CalendarEventTimelines timelines);
    CalendarEventResponse updateEvent(UUID eventId, CalendarEventRequest request);
    void deleteEvent(UUID eventId);
}
