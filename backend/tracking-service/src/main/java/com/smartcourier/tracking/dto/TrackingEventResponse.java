package com.smartcourier.tracking.dto;

import com.smartcourier.tracking.entity.DeliveryStatus;
import java.time.LocalDateTime;

public record TrackingEventResponse(
        String id,
        DeliveryStatus status,
        String location,
        String description,
        LocalDateTime eventTime
) {
}
