package com.smartcourier.delivery.client;

import com.smartcourier.delivery.dto.HubAvailabilityResponse;

public interface AdminHubClient {

    HubAvailabilityResponse getHubAvailability(String state);
}
