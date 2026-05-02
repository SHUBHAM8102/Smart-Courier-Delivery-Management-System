package com.smartcourier.admin.client;

import com.smartcourier.admin.dto.UserResponse;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class AuthClientImpl implements AuthClient {

    private final WebClient.Builder webClientBuilder;
    private final String internalToken;

    public AuthClientImpl(WebClient.Builder webClientBuilder, @Value("${app.internal-token}") String internalToken) {
        this.webClientBuilder = webClientBuilder;
        this.internalToken = internalToken;
    }

    @Override
    public List<UserResponse> getUsers() {
        return webClientBuilder.build()
                .get()
                .uri("http://auth-service/api/auth/internal/users")
                .header("X-Internal-Token", internalToken)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<UserResponse>>() {
                })
                .block();
    }
}
