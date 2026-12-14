package com.byventure.byventure_api.dto.response;

import java.util.Map;

public record ErrorResponse(
        String code,
        String message,
        Map<String, String> fieldErrors
) {
}
