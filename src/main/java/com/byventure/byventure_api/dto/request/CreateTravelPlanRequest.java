package com.byventure.byventure_api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * Создание поездки вместе с бюджетом, событиями и билетами за один запрос.
 * Все данные сохраняются в одной транзакции: либо маршрут целиком, либо ничего.
 */
public record CreateTravelPlanRequest(
        @NotBlank(message = "Введите название")
        @Size(max = 60, message = "Не более 60 символов")
        String title,

        @NotNull(message = "Выберите дату начала")
        LocalDate startDate,

        @NotNull(message = "Выберите дату завершения")
        LocalDate endDate,

        @NotNull(message = "Заполните бюджет")
        @Valid
        CreateTravelPlanBudgetRequest budget,

        @Valid
        List<CreateEventRequest> events,

        @Valid
        List<CreateTicketRequest> tickets
) {
}
