package com.byventure.byventure_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreatePublicationRequest(
        @NotNull(message = "Укажите путешествие")
        @Positive(message = "ID путешествия должен быть положительным")
        Long travelId,

        @NotBlank(message = "Укажите заголовок")
        @Size(max = 120, message = "Заголовок не должен превышать 120 символов")
        String title,

        @Size(max = 255, message = "Описание не должно превышать 255 символов")
        String description,

        @Size(max = 255, message = "Ссылка на обложку не должна превышать 255 символов")
        String coverPhotoUrl,

        @Size(max = 20, message = "Нельзя добавить больше 20 фотографий")
        List<@Size(max = 500, message = "Ссылка на фотографию не должна превышать 500 символов") String> photos
) {
}
