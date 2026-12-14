package com.byventure.byventure_api.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateFavouriteRequest(
        @NotNull(message = "Укажите публикацию")
        @Positive(message = "ID публикации должен быть положительным")
        Long publicationId
) {
}
