package com.smartcourier.admin.dto;

import java.time.LocalDateTime;

public record TrackingUpdatedEvent(
        String deliveryId,
        String trackingNumber,
        String status,
        String location,
        String description,
        LocalDateTime occurredAt
) {
}
