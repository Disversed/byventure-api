package com.byventure.byventure_api.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record FavouriteResponse(
        UUID userId,
        UUID publicationId,
        OffsetDateTime addedAt
) {
}
