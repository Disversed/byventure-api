package com.byventure.byventure_api.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.util.List;

public record CreateTravelPlanBudgetRequest(
        @NotNull(message = "Введите сумму бюджета")
        @DecimalMin(value = "0.01", message = "Сумма должна быть больше нуля")
        @Digits(integer = 9, fraction = 2, message = "Не более двух знаков после запятой")
        BigDecimal totalAmount,

        @Pattern(regexp = "^[A-Za-z]{3}$", message = "Код валюты должен состоять из 3 букв")
        String currency,

        @NotEmpty(message = "Выберите хотя бы одну категорию")
        List<@NotNull(message = "Категория не может быть пустой") Integer> categoryIds
) {
}
