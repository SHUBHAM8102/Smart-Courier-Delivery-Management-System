package com.smartcourier.auth.dto;

import com.smartcourier.auth.entity.Role;
import java.time.LocalDateTime;

public record UserResponse(
        String id,
        String fullName,
        String email,
        Role role,
        boolean active,
        LocalDateTime createdAt
) {
}
