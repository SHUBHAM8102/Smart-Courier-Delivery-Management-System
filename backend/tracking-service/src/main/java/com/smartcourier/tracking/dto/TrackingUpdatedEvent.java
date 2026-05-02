package com.smartcourier.tracking.dto;

import com.smartcourier.tracking.entity.DeliveryStatus;
import java.time.LocalDateTime;

public record TrackingUpdatedEvent(
        String deliveryId,
        String trackingNumber,
        DeliveryStatus status,
        String location,
        String description,
        LocalDateTime occurredAt
) {
}
