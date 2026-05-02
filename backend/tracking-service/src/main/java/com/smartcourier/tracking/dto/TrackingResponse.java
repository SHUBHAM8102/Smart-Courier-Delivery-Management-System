package com.smartcourier.tracking.dto;

import com.smartcourier.tracking.entity.DeliveryStatus;
import java.util.List;

public record TrackingResponse(
        String deliveryId,
        String trackingNumber,
        DeliveryStatus currentStatus,
        String currentWarehouse,
        List<TrackingEventResponse> events,
        List<DocumentResponse> documents
) {
}
