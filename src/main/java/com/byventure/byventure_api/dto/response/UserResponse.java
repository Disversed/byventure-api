package com.byventure.byventure_api.dto.response;

public record UserResponse(
        Long id,
        String username,
        String contact,
        String avatarUrl
) {
}
