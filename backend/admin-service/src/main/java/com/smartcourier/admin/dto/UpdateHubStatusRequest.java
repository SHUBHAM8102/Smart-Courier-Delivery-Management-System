package com.smartcourier.admin.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateHubStatusRequest(
        @NotNull(message = "Hub active status is required") Boolean active
) {
}
