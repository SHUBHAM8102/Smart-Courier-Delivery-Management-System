package com.smartcourier.delivery.repository;

import com.smartcourier.delivery.entity.Delivery;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryRepository extends JpaRepository<Delivery, String> {

    List<Delivery> findByCustomerIdOrderByCreatedAtDesc(String customerId);

    List<Delivery> findAllByOrderByCreatedAtDesc();

    Optional<Delivery> findByTrackingNumber(String trackingNumber);
}
