package com.smartcourier.tracking.dto;

import java.time.LocalDateTime;

public record DocumentFileResponse(
        String id,
        String deliveryId,
        String fileName,
        String contentType,
        String documentType,
        String base64Content,
        LocalDateTime uploadedAt
) {
}
