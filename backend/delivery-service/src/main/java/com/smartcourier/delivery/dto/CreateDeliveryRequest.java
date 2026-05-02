package com.smartcourier.delivery.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateDeliveryRequest(
        @NotBlank(message = "Delivery service is required")
        @Pattern(regexp = "Standard|Express|Same Day", message = "Delivery service must be Standard, Express, or Same Day")
        String serviceType,
        @NotBlank(message = "Special instructions are required")
        String specialInstructions,
        @NotNull(message = "Pickup address is required")
        @Valid AddressDto pickupAddress,
        @NotNull(message = "Destination address is required")
        @Valid AddressDto dropAddress,
        @NotNull(message = "Package details are required")
        @Valid PackageDetailsDto packageDetails
) {
}
