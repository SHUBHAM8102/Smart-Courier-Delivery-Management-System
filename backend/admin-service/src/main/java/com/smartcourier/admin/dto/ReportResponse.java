package com.smartcourier.admin.dto;

import java.time.LocalDateTime;

public record ReportResponse(
        String id,
        String title,
        String summary,
        LocalDateTime generatedAt
) {
}
