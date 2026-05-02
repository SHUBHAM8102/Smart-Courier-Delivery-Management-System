package com.smartcourier.admin.dto;

import java.time.LocalDateTime;

public record UserResponse(
        String id,
        String fullName,
        String email,
        String role,
        boolean active,
        LocalDateTime createdAt
) {
}
