package com.byventure.byventure_api.dto.response;

public record CheckAvailabilityResponse(
        boolean usernameAvailable,
        boolean contactAvailable
) {
}
