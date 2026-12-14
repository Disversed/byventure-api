package com.byventure.byventure_api.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventResponse(
        Long id,
        Long travelId,
        String title,
        String address,
        LocalDate eventDate,
        LocalTime eventTime
) {
}
