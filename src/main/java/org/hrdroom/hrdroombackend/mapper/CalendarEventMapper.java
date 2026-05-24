package org.hrdroom.hrdroombackend.mapper;

import org.hrdroom.hrdroombackend.model.entity.CalendarEvent;
import org.hrdroom.hrdroombackend.model.request.CalendarEventRequest;
import org.hrdroom.hrdroombackend.model.response.CalendarEventResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CalendarEventMapper {

    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdBy", source = "userId")
    CalendarEventResponse toResponse(CalendarEvent calendarEvent);

    List<CalendarEventResponse> toResponseList(List<CalendarEvent> calendarEvents);

    @Mapping(target = "calendarEventId", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "categoryId", source = "categoryId")
    CalendarEvent toEntity(CalendarEventRequest request);
}
