package com.byventure.byventure_api.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ArchivedResponse(
        UUID userId,
        UUID travelId,
        OffsetDateTime archivedAt
) {
}
