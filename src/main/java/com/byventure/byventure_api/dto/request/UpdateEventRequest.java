package com.byventure.byventure_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record UpdateEventRequest(
        @NotBlank(message = "Введите название")
        @Size(max = 60, message = "Не более 60 символов")
        String title,

        @NotBlank(message = "Введите адрес")
        @Size(max = 120, message = "Не более 120 символов")
        String address,

        @NotNull(message = "Выберите дату события")
        LocalDate eventDate,

        @NotNull(message = "Выберите время события")
        LocalTime eventTime
) {
}
