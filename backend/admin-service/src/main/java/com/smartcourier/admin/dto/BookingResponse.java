package com.smartcourier.admin.dto;

import com.smartcourier.admin.entity.DeliveryStatus;

public record BookingResponse(
        String bookingId,
        String customerId,
        String customerName,
        String customerEmail,
        String trackingNumber,
        String pickupAddress,
        String deliveryAddress,
        DeliveryStatus status,
        String bookingDateTime,
        String currentWarehouse
) {
}
