package com.smartcourier.tracking.service;

import com.smartcourier.tracking.dto.DeliveryProofResponse;
import com.smartcourier.tracking.dto.DocumentFileResponse;
import com.smartcourier.tracking.dto.DocumentResponse;
import com.smartcourier.tracking.dto.TrackingResponse;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface TrackingService {

    TrackingResponse getTrackingByNumber(String trackingNumber);

    DocumentResponse uploadDocument(String deliveryId, String documentType, MultipartFile file);

    List<DocumentFileResponse> getDocuments(String deliveryId);

    DeliveryProofResponse getProof(String deliveryId);
}
