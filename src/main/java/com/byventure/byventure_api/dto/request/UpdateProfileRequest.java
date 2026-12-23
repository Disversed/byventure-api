package com.byventure.byventure_api.dto.request;

public record UpdateProfileRequest(
        String displayName,
        String avatarUrl
) {
}
