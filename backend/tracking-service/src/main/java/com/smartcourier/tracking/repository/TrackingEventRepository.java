package com.smartcourier.tracking.repository;

import com.smartcourier.tracking.entity.TrackingEvent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrackingEventRepository extends JpaRepository<TrackingEvent, String> {

    List<TrackingEvent> findByTrackingNumberOrderByEventTimeAsc(String trackingNumber);

    List<TrackingEvent> findByDeliveryIdOrderByEventTimeAsc(String deliveryId);

    Optional<TrackingEvent> findFirstByTrackingNumberOrderByEventTimeDesc(String trackingNumber);
}
