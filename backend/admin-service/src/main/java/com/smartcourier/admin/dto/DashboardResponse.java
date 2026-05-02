package com.smartcourier.admin.dto;

public record DashboardResponse(
        long totalDeliveries,
        long deliveredCount,
        long delayedCount,
        long activeUsers,
        long hubs
) {
}
