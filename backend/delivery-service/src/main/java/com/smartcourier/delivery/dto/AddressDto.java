package com.smartcourier.delivery.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AddressDto(
        @NotBlank(message = "Contact name is required") String contactName,
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "\\d{10}", message = "Phone number must be 10 digits")
        String phoneNumber,
        @NotBlank(message = "Address line 1 is required") String line1,
        @NotBlank(message = "Address line 2 is required") String line2,
        @NotBlank(message = "City is required") String city,
        @NotBlank(message = "State is required") String state,
        @NotBlank(message = "Postal code is required") String postalCode,
        @NotBlank(message = "Country is required") String country
) {
}
