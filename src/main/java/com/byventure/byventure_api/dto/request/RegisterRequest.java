package com.byventure.byventure_api.dto.request;

public record RegisterRequest(
        String username,
        String contact,
        String password
) {
}
