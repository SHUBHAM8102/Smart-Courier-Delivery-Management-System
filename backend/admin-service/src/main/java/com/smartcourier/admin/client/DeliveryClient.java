package com.smartcourier.admin.client;

import com.smartcourier.admin.dto.DeliveryResponse;
import com.smartcourier.admin.dto.ResolveDeliveryRequest;
import java.util.List;

public interface DeliveryClient {

    List<DeliveryResponse> getAllDeliveries();

    DeliveryResponse updateDeliveryStatus(String deliveryId, ResolveDeliveryRequest request);
}
