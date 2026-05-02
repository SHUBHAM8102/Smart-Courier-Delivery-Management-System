package com.smartcourier.delivery.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PackageDetailsDto(
        @NotBlank(message = "Item description is required") String itemDescription,
        @DecimalMin(value = "0.1", message = "Weight must be at least 0.1 kg") double weightKg,
        @DecimalMin(value = "1.0", message = "Length must be at least 1 cm") double lengthCm,
        @DecimalMin(value = "1.0", message = "Width must be at least 1 cm") double widthCm,
        @DecimalMin(value = "1.0", message = "Height must be at least 1 cm") double heightCm,
        @NotNull(message = "Declared value is required")
        @DecimalMin(value = "1.0", message = "Declared value must be at least 1")
        BigDecimal declaredValue
) {
}
