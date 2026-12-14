package com.byventure.byventure_api.mapper;

import com.byventure.byventure_api.dto.response.BudgetCategoryBreakdownResponse;
import com.byventure.byventure_api.dto.response.BudgetCategoryResponse;
import com.byventure.byventure_api.entity.BudgetCategory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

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

    public BudgetCategoryBreakdownResponse toBreakdown(BudgetCategory category, BigDecimal spentAmount) {
        return new BudgetCategoryBreakdownResponse(
                category.getId(),
                category.getCode(),
                category.getName(),
                category.getIconKey(),
                spentAmount
        );
    }
}
