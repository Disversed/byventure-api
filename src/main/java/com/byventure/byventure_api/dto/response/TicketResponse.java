package com.byventure.byventure_api.dto.response;

import com.byventure.byventure_api.entity.TicketType;
import java.time.LocalDate;
import java.time.LocalTime;

public record TicketResponse(
        Long id,
        Long travelId,
        Integer categoryId,
        String categoryCode,
        String categoryName,
        TicketType type,
        String title,
        LocalDate ticketDate,
        String fromAddress,
        LocalTime fromTime,
        String toAddress,
        LocalTime toTime
) {
}
