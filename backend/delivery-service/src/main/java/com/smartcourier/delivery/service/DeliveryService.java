package com.smartcourier.delivery.service;

import com.smartcourier.delivery.dto.CreateDeliveryRequest;
import com.smartcourier.delivery.dto.DeliveryResponse;
import com.smartcourier.delivery.dto.DeliveryStatusUpdateRequest;
import java.util.List;

public interface DeliveryService {

    DeliveryResponse createDelivery(String customerId, CreateDeliveryRequest request);

    List<DeliveryResponse> getMyDeliveries(String customerId);

    List<DeliveryResponse> getAllDeliveries();

    DeliveryResponse getDeliveryById(String deliveryId, String requesterId, boolean adminRequest);

    DeliveryResponse updateStatus(String deliveryId, DeliveryStatusUpdateRequest request);
}
