package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.calendarEvent.CalendarEventTimelines;
import org.hrdroom.hrdroombackend.model.request.CalendarEventRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.CalendarEventResponse;
import org.hrdroom.hrdroombackend.service.CalendarEventService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/calendar-events")
@RequiredArgsConstructor
@Tag(name = "Calendar Event Management", description = "Endpoints for managing calendar events")
public class CalendarEventController {

    private final CalendarEventService calendarEventService;

    @PostMapping
    @Operation(summary = "Create a new calendar event")
    public ApiResponse<CalendarEventResponse> createEvent(@Valid @RequestBody CalendarEventRequest request) {
        CalendarEventResponse response = calendarEventService.createEvent(request);
        return ApiResponse.success("Calendar event created successfully", response, HttpStatus.CREATED);
    }

    @GetMapping("/{eventId}")
    @Operation(summary = "Get calendar event by ID")
    public ApiResponse<CalendarEventResponse> getEventById(@PathVariable UUID eventId) {
        CalendarEventResponse response = calendarEventService.getEventById(eventId);
        return ApiResponse.success("Calendar event retrieved successfully", response);
    }

    @GetMapping("/my")
    @Operation(summary = "Get current user's calendar events")
    public ApiResponse<List<CalendarEventResponse>> getMyEvents(
            @RequestParam(value = "className", required = false) String className,
            @RequestParam(value = "timelines", required = false) CalendarEventTimelines timelines
    ) {
        List<CalendarEventResponse> response = calendarEventService.getMyEvents(className, timelines);
        return ApiResponse.success("Calendar events retrieved successfully", response);
    }

    @PutMapping("/{eventId}")
    @Operation(summary = "Update an existing calendar event")
    public ApiResponse<CalendarEventResponse> updateEvent(@PathVariable UUID eventId, @Valid @RequestBody CalendarEventRequest request) {
        CalendarEventResponse response = calendarEventService.updateEvent(eventId, request);
        return ApiResponse.success("Calendar event updated successfully", response);
    }

    @DeleteMapping("/{eventId}")
    @Operation(summary = "Delete a calendar event")
    public ApiResponse<Void> deleteEvent(@PathVariable UUID eventId) {
        calendarEventService.deleteEvent(eventId);
        return ApiResponse.success("Calendar event deleted successfully", null);
    }
}
