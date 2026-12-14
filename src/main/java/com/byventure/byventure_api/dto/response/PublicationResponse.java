
package com.byventure.byventure_api.dto.response;

import java.time.OffsetDateTime;
import java.util.List;

public record PublicationResponse(
        Long id,
        Long userId,
        Long travelId,
        String title,
        String description,
        String coverPhotoUrl,
        List<String> photos,
        OffsetDateTime publishedAt
) {
}
