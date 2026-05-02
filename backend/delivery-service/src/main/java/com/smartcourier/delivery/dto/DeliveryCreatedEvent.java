package com.smartcourier.delivery.dto;

import com.smartcourier.delivery.entity.DeliveryStatus;
import java.time.LocalDateTime;

public record DeliveryCreatedEvent(
        String deliveryId,
        String customerId,
        String trackingNumber,
        DeliveryStatus status,
        String originWarehouse,
        String destinationWarehouse,
        String currentWarehouse,
        LocalDateTime occurredAt
) {
}
