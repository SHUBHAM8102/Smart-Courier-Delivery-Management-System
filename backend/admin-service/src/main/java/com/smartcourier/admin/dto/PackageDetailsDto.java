package com.smartcourier.admin.dto;

import java.math.BigDecimal;

public record PackageDetailsDto(
        String itemDescription,
        double weightKg,
        double lengthCm,
        double widthCm,
        double heightCm,
        BigDecimal declaredValue
) {
}
