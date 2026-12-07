package com.byventure.byventure_api.mapper;

import com.byventure.byventure_api.dto.response.EventResponse;
import com.byventure.byventure_api.entity.Event;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public EventResponse toResponse(Event event) {
        return new EventResponse(
                event.getId(),
                event.getTravel().getId(),
                event.getTitle(),
                event.getAddress(),
                event.getEventDate(),
                event.getEventTime()
        );
    }
}
