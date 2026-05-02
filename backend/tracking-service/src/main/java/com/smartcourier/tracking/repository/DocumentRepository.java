package com.smartcourier.tracking.repository;

import com.smartcourier.tracking.entity.Document;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, String> {

    List<Document> findByDeliveryIdOrderByUploadedAtDesc(String deliveryId);

    List<Document> findByDeliveryIdInOrderByUploadedAtDesc(List<String> deliveryIds);
}
