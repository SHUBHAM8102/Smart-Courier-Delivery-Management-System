package com.smartcourier.tracking.dto;

import java.time.LocalDateTime;

public record DeliveryProofResponse(
        String deliveryId,
        String fileName,
        String contentType,
        String base64Content,
        LocalDateTime receivedAt
) {
}
