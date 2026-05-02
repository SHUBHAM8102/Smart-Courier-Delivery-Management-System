package com.smartcourier.admin.client;

import com.smartcourier.admin.dto.DeliveryResponse;
import com.smartcourier.admin.dto.ResolveDeliveryRequest;
import com.smartcourier.admin.exception.ApiException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class DeliveryClientImpl implements DeliveryClient {

    private final WebClient.Builder webClientBuilder;
    private final String internalToken;

    public DeliveryClientImpl(WebClient.Builder webClientBuilder, @Value("${app.internal-token}") String internalToken) {
        this.webClientBuilder = webClientBuilder;
        this.internalToken = internalToken;
    }

    @Override
    public List<DeliveryResponse> getAllDeliveries() {
        try {
            return webClientBuilder.build()
                    .get()
                    .uri("http://delivery-service/api/deliveries/internal/all")
                    .header("X-Internal-Token", internalToken)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<DeliveryResponse>>() {
                    })
                    .block();
        } catch (WebClientResponseException ex) {
            throw toApiException(ex);
        }
    }

    @Override
    public DeliveryResponse updateDeliveryStatus(String deliveryId, ResolveDeliveryRequest request) {
        try {
            return webClientBuilder.build()
                    .put()
                    .uri("http://delivery-service/api/deliveries/internal/{id}/status", deliveryId)
                    .header("X-Internal-Token", internalToken)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(DeliveryResponse.class)
                    .block();
        } catch (WebClientResponseException ex) {
            throw toApiException(ex);
        }
    }

    private ApiException toApiException(WebClientResponseException ex) {
        return new ApiException(HttpStatus.valueOf(ex.getStatusCode().value()), extractMessage(ex.getResponseBodyAsString()));
    }

    private String extractMessage(String body) {
        String marker = "\"message\":\"";
        int start = body == null ? -1 : body.indexOf(marker);
        if (start < 0) {
            return "Delivery service request failed";
        }
        int valueStart = start + marker.length();
        int valueEnd = body.indexOf('"', valueStart);
        return valueEnd > valueStart ? body.substring(valueStart, valueEnd) : "Delivery service request failed";
    }
}
