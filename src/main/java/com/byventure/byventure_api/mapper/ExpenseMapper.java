package com.byventure.byventure_api.mapper;

import com.byventure.byventure_api.dto.response.ExpenseResponse;
import com.byventure.byventure_api.entity.Expense;
import org.springframework.stereotype.Component;

@Component
public class ExpenseMapper {

    public ExpenseResponse toResponse(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getTravel().getId(),
                expense.getCategory().getId(),
                expense.getCategory().getCode(),
                expense.getCategory().getName(),
                expense.getTitle(),
                expense.getAmount(),
                expense.getExpenseDate(),
                expense.getCreatedAt()
        );
    }
}
