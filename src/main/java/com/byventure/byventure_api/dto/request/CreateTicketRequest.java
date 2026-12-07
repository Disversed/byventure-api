package com.byventure.byventure_api.dto.request;

import com.byventure.byventure_api.entity.TicketType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateTicketRequest(
        @NotNull(message = "Выберите тип билета")
        TicketType type,

        @NotNull(message = "Выберите категорию")
        Integer categoryId,

        @NotBlank(message = "Введите название")
        @Size(max = 60, message = "Не более 60 символов")
        String title,

        @NotNull(message = "Выберите дату")
        LocalDate ticketDate,

        @NotBlank(message = "Введите адрес отправления")
        @Size(max = 120, message = "Не более 120 символов")
        String fromAddress,

        @NotNull(message = "Выберите время отправления")
        LocalTime fromTime,

        @Size(max = 120, message = "Не более 120 символов")
        String toAddress,

        LocalTime toTime
) {
}
