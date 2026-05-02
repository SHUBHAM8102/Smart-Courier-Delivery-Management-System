package com.smartcourier.admin.dto;

public record HubResponse(
        String id,
        String name,
        String city,
        String state,
        String managerName,
        boolean active
) {
}
