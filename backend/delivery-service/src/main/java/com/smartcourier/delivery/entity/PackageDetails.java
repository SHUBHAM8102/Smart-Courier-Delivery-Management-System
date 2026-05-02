package com.smartcourier.delivery.entity;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageDetails {

    private String itemDescription;
    private double weightKg;
    private double lengthCm;
    private double widthCm;
    private double heightCm;
    private BigDecimal declaredValue;
}
