package com.smartcourier.admin.dto;

public record AddressDto(
        String contactName,
        String phoneNumber,
        String line1,
        String line2,
        String city,
        String state,
        String postalCode,
        String country
) {
}
