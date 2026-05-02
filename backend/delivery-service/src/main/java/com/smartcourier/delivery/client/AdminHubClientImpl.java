package com.smartcourier.delivery.client;

import com.smartcourier.delivery.dto.HubAvailabilityResponse;
import com.smartcourier.delivery.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class AdminHubClientImpl implements AdminHubClient {

    private final RestTemplate restTemplate;
    private final String internalToken;

    public AdminHubClientImpl(RestTemplate restTemplate, @Value("${app.internal-token}") String internalToken) {
        this.restTemplate = restTemplate;
        this.internalToken = internalToken;
    }

    @Override
    public HubAvailabilityResponse getHubAvailability(String state) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Internal-Token", internalToken);
            ResponseEntity<HubAvailabilityResponse> response = restTemplate.exchange(
                    "http://admin-service/api/admin/internal/hubs/state/{state}",
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    HubAvailabilityResponse.class,
                    state
            );
            return response.getBody();
        } catch (RestClientException ex) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Could not verify hub availability");
        }
    }
}
