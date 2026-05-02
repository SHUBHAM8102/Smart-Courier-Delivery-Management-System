package com.smartcourier.delivery.entity;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "deliveries")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String customerId;

    @Column(nullable = false, unique = true)
    private String trackingNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    @Column(nullable = false)
    private String serviceType;

    @Column(length = 1000)
    private String specialInstructions;

    @Column
    private BigDecimal deliveryPrice;

    @Column
    private String originWarehouse;

    @Column
    private String destinationWarehouse;

    @Column
    private String currentWarehouse;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "contactName", column = @Column(name = "pickup_contact_name")),
            @AttributeOverride(name = "phoneNumber", column = @Column(name = "pickup_phone_number")),
            @AttributeOverride(name = "line1", column = @Column(name = "pickup_line1")),
            @AttributeOverride(name = "line2", column = @Column(name = "pickup_line2")),
            @AttributeOverride(name = "city", column = @Column(name = "pickup_city")),
            @AttributeOverride(name = "state", column = @Column(name = "pickup_state")),
            @AttributeOverride(name = "postalCode", column = @Column(name = "pickup_postal_code")),
            @AttributeOverride(name = "country", column = @Column(name = "pickup_country"))
    })
    private Address pickupAddress;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "contactName", column = @Column(name = "drop_contact_name")),
            @AttributeOverride(name = "phoneNumber", column = @Column(name = "drop_phone_number")),
            @AttributeOverride(name = "line1", column = @Column(name = "drop_line1")),
            @AttributeOverride(name = "line2", column = @Column(name = "drop_line2")),
            @AttributeOverride(name = "city", column = @Column(name = "drop_city")),
            @AttributeOverride(name = "state", column = @Column(name = "drop_state")),
            @AttributeOverride(name = "postalCode", column = @Column(name = "drop_postal_code")),
            @AttributeOverride(name = "country", column = @Column(name = "drop_country"))
    })
    private Address dropAddress;

    @Embedded
    private PackageDetails packageDetails;

    @CreationTimestamp
    @Column(nullable = false, updatable = false, columnDefinition = "timestamp(6) default current_timestamp")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false, columnDefinition = "timestamp(6) default current_timestamp")
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        if (status == null) {
            status = DeliveryStatus.BOOKED;
        }
    }
}
