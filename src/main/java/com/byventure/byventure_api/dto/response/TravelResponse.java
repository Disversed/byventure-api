package com.byventure.byventure_api.dto.response;

import java.time.Instant;
import java.time.LocalDate;

public record TravelResponse(
        Long id,
        String title,
        LocalDate startDate,
        LocalDate endDate,
        long durationDays,
        Instant createdAt,
        Instant updatedAt,
        BudgetResponse budget
) {
}
