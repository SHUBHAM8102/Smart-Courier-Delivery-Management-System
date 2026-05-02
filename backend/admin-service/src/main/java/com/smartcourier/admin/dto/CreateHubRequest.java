package com.smartcourier.admin.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateHubRequest(
        @NotBlank(message = "Hub name is required") String name,
        @NotBlank(message = "City is required") String city,
        @NotBlank(message = "State is required") String state,
        @NotBlank(message = "Manager name is required") String managerName
) {
}
