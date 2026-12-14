package com.byventure.byventure_api.dto.response;

import java.math.BigDecimal;

public record BudgetCategoryBreakdownResponse(
        Integer id,
        String code,
        String name,
        String iconKey,
        BigDecimal spentAmount
) {
}
