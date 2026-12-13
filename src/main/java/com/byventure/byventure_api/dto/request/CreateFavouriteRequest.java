package com.byventure.byventure_api.dto.request;

import jakarta.validation.constraints.NotNull;

public record CreateFavouriteRequest(
        @NotNull(message = "Укажите пользователя")
        Long userId,

        @NotNull(message = "Укажите публикацию")
        Long publicationId
) {
}
