package com.byventure.byventure_api.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ExpenseResponse(
        Long id,
        Long travelId,
        Integer categoryId,
        String categoryCode,
        String categoryName,
        String title,
        BigDecimal amount,
        LocalDate expenseDate,
        Instant createdAt
) {
}
