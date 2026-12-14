package com.byventure.byventure_api.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateArchivedRequest(
        @NotNull(message = "Укажите путешествие")
        @Positive(message = "ID путешествия должен быть положительным")
        Long travelId
) {
}
