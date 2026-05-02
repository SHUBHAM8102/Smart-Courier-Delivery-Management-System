package com.smartcourier.tracking.dto;

import java.time.LocalDateTime;

public record DocumentResponse(
        String id,
        String deliveryId,
        String fileName,
        String contentType,
        String documentType,
        LocalDateTime uploadedAt
) {
}
