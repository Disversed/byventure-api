package com.byventure.byventure_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreatePublicationRequest(
        @NotNull(message = "Укажите пользователя")
        Long userId,

        @NotNull(message = "Укажите путешествие")
        Long travelId,

        @NotBlank(message = "Укажите заголовок")
        @Size(max = 120, message = "Заголовок не должен превышать 120 символов")
        String title,

        String description,
        String coverPhotoUrl,
        List<String> photos
) {
}
