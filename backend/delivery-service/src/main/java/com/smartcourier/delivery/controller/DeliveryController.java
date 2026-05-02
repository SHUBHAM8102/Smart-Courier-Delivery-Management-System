package com.smartcourier.delivery.controller;

import com.smartcourier.delivery.dto.CreateDeliveryRequest;
import com.smartcourier.delivery.dto.DeliveryResponse;
import com.smartcourier.delivery.dto.DeliveryStatusUpdateRequest;
import com.smartcourier.delivery.exception.ApiException;
import com.smartcourier.delivery.service.DeliveryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    @Value("${app.internal-token}")
    private String internalToken;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<DeliveryResponse> getMyDeliveries(Authentication authentication) {
        return deliveryService.getMyDeliveries(authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    public DeliveryResponse createDelivery(@Valid @RequestBody CreateDeliveryRequest request, Authentication authentication) {
        return deliveryService.createDelivery(authentication.getName(), request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public DeliveryResponse getDelivery(@PathVariable String id, Authentication authentication) {
        boolean isAdmin = AuthorityUtils.authorityListToSet(authentication.getAuthorities()).contains("ROLE_ADMIN");
        return deliveryService.getDeliveryById(id, authentication.getName(), isAdmin);
    }

    @GetMapping("/internal/all")
    public List<DeliveryResponse> getAllDeliveries(@RequestHeader("X-Internal-Token") String token) {
        validateInternalToken(token);
        return deliveryService.getAllDeliveries();
    }

    @PutMapping("/internal/{id}/status")
    public DeliveryResponse updateStatus(
            @PathVariable String id,
            @RequestHeader("X-Internal-Token") String token,
            @Valid @RequestBody DeliveryStatusUpdateRequest request
    ) {
        validateInternalToken(token);
        return deliveryService.updateStatus(id, request);
    }

    private void validateInternalToken(String token) {
        if (!internalToken.equals(token)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid internal token");
        }
    }
}
