package com.smartcourier.admin.dto;

public record HubAvailabilityResponse(
        boolean serviceable,
        String state,
        String hubName,
        String city
) {
}
