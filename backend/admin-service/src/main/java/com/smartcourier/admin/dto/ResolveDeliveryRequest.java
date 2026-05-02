package com.smartcourier.admin.dto;

import com.smartcourier.admin.entity.DeliveryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ResolveDeliveryRequest(
        @NotNull DeliveryStatus status,
        @NotBlank String note,
        String currentWarehouse
) {
}
