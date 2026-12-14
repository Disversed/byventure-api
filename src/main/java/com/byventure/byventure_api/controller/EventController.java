package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.CreateEventRequest;
import com.byventure.byventure_api.dto.request.UpdateEventRequest;
import com.byventure.byventure_api.dto.response.EventResponse;
import com.byventure.byventure_api.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/travels/{travelId}/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<EventResponse> list(
            @PathVariable("travelId") Long travelId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return eventService.list(travelId, authorizationHeader);
    }

    @PostMapping
    public ResponseEntity<EventResponse> create(
            @PathVariable("travelId") Long travelId,
            @Valid @RequestBody CreateEventRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(eventService.create(travelId, request, authorizationHeader));
    }

    @PutMapping("/{eventId}")
    public EventResponse update(
            @PathVariable("travelId") Long travelId,
            @PathVariable("eventId") Long eventId,
            @Valid @RequestBody UpdateEventRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return eventService.update(travelId, eventId, request, authorizationHeader);
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<Void> delete(
            @PathVariable("travelId") Long travelId,
            @PathVariable("eventId") Long eventId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        eventService.delete(travelId, eventId, authorizationHeader);
        return ResponseEntity.noContent().build();
    }
}
