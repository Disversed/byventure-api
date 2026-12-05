package com.byventure.byventure_api.dto.response;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record PublicationResponse(
        UUID id,
        UUID userId,
        UUID travelId,
        String title,
        String description,
        String coverPhotoUrl,
        List<String> photos,
        OffsetDateTime publishedAt
) {
}
