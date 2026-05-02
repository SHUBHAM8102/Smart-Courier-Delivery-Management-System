package com.smartcourier.delivery.dto;

import com.smartcourier.delivery.entity.DeliveryStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DeliveryResponse(
        String id,
        String customerId,
        String trackingNumber,
        DeliveryStatus status,
        String serviceType,
        String specialInstructions,
        BigDecimal deliveryPrice,
        String originWarehouse,
        String destinationWarehouse,
        String currentWarehouse,
        AddressDto pickupAddress,
        AddressDto dropAddress,
        PackageDetailsDto packageDetails,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
