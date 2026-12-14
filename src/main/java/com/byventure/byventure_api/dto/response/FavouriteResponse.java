
package com.byventure.byventure_api.dto.response;

import java.time.OffsetDateTime;

public record FavouriteResponse(
        Long userId,
        Long publicationId,
        OffsetDateTime addedAt
) {
}
