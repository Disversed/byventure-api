package com.byventure.byventure_api.mapper;

import com.byventure.byventure_api.dto.response.TicketResponse;
import com.byventure.byventure_api.entity.Ticket;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    public TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTravel().getId(),
                ticket.getCategory().getId(),
                ticket.getCategory().getCode(),
                ticket.getCategory().getName(),
                ticket.getType(),
                ticket.getTitle(),
                ticket.getTicketDate(),
                ticket.getFromAddress(),
                ticket.getFromTime(),
                ticket.getToAddress(),
                ticket.getToTime()
        );
    }
}
