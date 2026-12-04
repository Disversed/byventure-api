package com.byventure.byventure_api.dto.response;

public record BudgetCategoryResponse(
        Integer id,
        String code,
        String name,
        String iconKey
) {
}
