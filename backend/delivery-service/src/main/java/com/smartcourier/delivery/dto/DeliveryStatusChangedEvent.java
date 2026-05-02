package com.smartcourier.delivery.dto;

import com.smartcourier.delivery.entity.DeliveryStatus;
import java.time.LocalDateTime;

public record DeliveryStatusChangedEvent(
        String deliveryId,
        String trackingNumber,
        DeliveryStatus status,
        String note,
        String currentWarehouse,
        LocalDateTime occurredAt
) {
}
