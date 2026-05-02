package com.smartcourier.tracking.dto;

import com.smartcourier.tracking.entity.DeliveryStatus;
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
