package com.byventure.byventure_api.dto.request;

import jakarta.validation.constraints.NotNull;

public record CreateArchivedRequest(
        @NotNull(message = "Укажите пользователя")
        Long userId,

        @NotNull(message = "Укажите путешествие")
        Long travelId
) {
}
