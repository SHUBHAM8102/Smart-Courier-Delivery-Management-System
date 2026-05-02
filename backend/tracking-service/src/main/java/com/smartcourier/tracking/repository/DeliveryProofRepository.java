package com.smartcourier.tracking.repository;

import com.smartcourier.tracking.entity.DeliveryProof;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryProofRepository extends JpaRepository<DeliveryProof, String> {

    Optional<DeliveryProof> findByDeliveryId(String deliveryId);

    Optional<DeliveryProof> findFirstByDeliveryIdInOrderByReceivedAtDesc(List<String> deliveryIds);
}
