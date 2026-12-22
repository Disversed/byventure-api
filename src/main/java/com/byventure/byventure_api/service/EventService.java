package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CreateEventRequest;
import com.byventure.byventure_api.dto.request.UpdateEventRequest;
import com.byventure.byventure_api.dto.response.EventResponse;
import com.byventure.byventure_api.entity.Event;
import com.byventure.byventure_api.entity.Travel;
import com.byventure.byventure_api.exception.ApiException;
import com.byventure.byventure_api.mapper.EventMapper;
import com.byventure.byventure_api.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventService {

    private final TravelService travelService;
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    public EventService(TravelService travelService,
                        EventRepository eventRepository,
                        EventMapper eventMapper) {
        this.travelService = travelService;
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;
    }

    @Transactional(readOnly = true)
    public List<EventResponse> list(Long travelId, String authorizationHeader) {
        Travel travel = travelService.requireReadableTravel(travelId, authorizationHeader);
        return eventRepository.findAllByTravel_IdOrderByEventDateAscEventTimeAscIdAsc(travel.getId())
                .stream()
                .map(eventMapper::toResponse)
                .toList();
    }

    @Transactional
    public EventResponse create(Long travelId,
                                CreateEventRequest request,
                                String authorizationHeader) {
        Travel travel = travelService.requireOwnedTravel(travelId, authorizationHeader);

        Event event = new Event(
                travel,
                request.title().trim(),
                request.address().trim(),
                request.eventDate(),
                request.eventTime()
        );
        eventRepository.save(event);

        return eventMapper.toResponse(event);
    }

    @Transactional
    public EventResponse update(Long travelId,
                                Long eventId,
                                UpdateEventRequest request,
                                String authorizationHeader) {
        Travel travel = travelService.requireOwnedTravel(travelId, authorizationHeader);
        Event event = requireEvent(eventId, travel.getId());

        event.update(
                request.title().trim(),
                request.address().trim(),
                request.eventDate(),
                request.eventTime()
        );

        return eventMapper.toResponse(event);
    }

    @Transactional
    public void delete(Long travelId, Long eventId, String authorizationHeader) {
        Travel travel = travelService.requireOwnedTravel(travelId, authorizationHeader);
        Event event = requireEvent(eventId, travel.getId());
        eventRepository.delete(event);
    }

    private Event requireEvent(Long eventId, Long travelId) {
        return eventRepository.findByIdAndTravel_Id(eventId, travelId)
                .orElseThrow(() -> ApiException.notFound("EVENT_NOT_FOUND", "Событие не найдено"));
    }
}
