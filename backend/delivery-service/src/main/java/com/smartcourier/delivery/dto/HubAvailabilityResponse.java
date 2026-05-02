package com.smartcourier.delivery.dto;

public record HubAvailabilityResponse(
        boolean serviceable,
        String state,
        String hubName,
        String city
) {
}
