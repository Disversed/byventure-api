package com.byventure.byventure_api.mapper;

import com.byventure.byventure_api.dto.response.BudgetCategoryResponse;
import com.byventure.byventure_api.entity.BudgetCategory;
import org.springframework.stereotype.Component;

@Component
public class BudgetCategoryMapper {

    public BudgetCategoryResponse toResponse(BudgetCategory category) {
        return new BudgetCategoryResponse(
                category.getId(),
                category.getCode(),
                category.getName(),
                category.getIconKey()
        );
    }
}
