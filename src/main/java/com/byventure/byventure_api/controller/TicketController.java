package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.CreateTicketRequest;
import com.byventure.byventure_api.dto.request.UpdateTicketRequest;
import com.byventure.byventure_api.dto.response.TicketResponse;
import com.byventure.byventure_api.service.TicketService;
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
@RequestMapping("/api/v1/travels/{travelId}/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public List<TicketResponse> list(
            @PathVariable("travelId") Long travelId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return ticketService.list(travelId, authorizationHeader);
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(
            @PathVariable("travelId") Long travelId,
            @Valid @RequestBody CreateTicketRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ticketService.create(travelId, request, authorizationHeader));
    }

    @PutMapping("/{ticketId}")
    public TicketResponse update(
            @PathVariable("travelId") Long travelId,
            @PathVariable("ticketId") Long ticketId,
            @Valid @RequestBody UpdateTicketRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return ticketService.update(travelId, ticketId, request, authorizationHeader);
    }

    @DeleteMapping("/{ticketId}")
    public ResponseEntity<Void> delete(
            @PathVariable("travelId") Long travelId,
            @PathVariable("ticketId") Long ticketId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        ticketService.delete(travelId, ticketId, authorizationHeader);
        return ResponseEntity.noContent().build();
    }
}
