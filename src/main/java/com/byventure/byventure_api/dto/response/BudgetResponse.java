package com.byventure.byventure_api.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BudgetResponse(
        Long id,
        BigDecimal totalAmount,
        String currency,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        Instant updatedAt,
        List<BudgetCategoryBreakdownResponse> categories
) {
}
