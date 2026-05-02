package com.smartcourier.auth.dto;

public record AuthResponse(
        String accessToken,
        UserResponse user
) {
}
