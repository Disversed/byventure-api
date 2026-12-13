
package com.byventure.byventure_api.dto.response;

import java.time.OffsetDateTime;

public record ArchivedResponse(
        Long userId,
        Long travelId,
        OffsetDateTime archivedAt
) {
}
