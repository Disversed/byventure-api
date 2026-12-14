package com.byventure.byventure_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateTravelRequest(
        @NotBlank(message = "Введите название")
        @Size(max = 60, message = "Не более 60 символов")
        String title,

        @NotNull(message = "Выберите дату начала")
        LocalDate startDate,

        @NotNull(message = "Выберите дату завершения")
        LocalDate endDate
) {
}
