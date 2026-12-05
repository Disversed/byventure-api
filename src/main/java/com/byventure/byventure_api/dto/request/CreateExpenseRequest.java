package com.byventure.byventure_api.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateExpenseRequest(
        @NotNull(message = "Выберите категорию")
        Integer categoryId,

        @NotBlank(message = "Введите название")
        @Size(max = 100, message = "Не более 100 символов")
        String title,

        @NotNull(message = "Введите сумму")
        @DecimalMin(value = "0.01", message = "Сумма должна быть больше нуля")
        @Digits(integer = 9, fraction = 2, message = "Не более двух знаков после запятой")
        BigDecimal amount,

        @NotNull(message = "Выберите дату траты")
        LocalDate expenseDate
) {
}
