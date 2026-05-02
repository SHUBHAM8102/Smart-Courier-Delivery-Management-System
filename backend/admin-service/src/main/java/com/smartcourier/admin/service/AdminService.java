package com.smartcourier.admin.service;

import com.smartcourier.admin.dto.DashboardResponse;
import com.smartcourier.admin.dto.DeliveryResponse;
import com.smartcourier.admin.dto.BookingResponse;
import com.smartcourier.admin.dto.CreateHubRequest;
import com.smartcourier.admin.dto.HubAvailabilityResponse;
import com.smartcourier.admin.dto.HubCoverageResponse;
import com.smartcourier.admin.dto.HubResponse;
import com.smartcourier.admin.dto.ReportResponse;
import com.smartcourier.admin.dto.ResolveDeliveryRequest;
import com.smartcourier.admin.dto.UpdateHubStatusRequest;
import com.smartcourier.admin.dto.UserResponse;
import java.util.List;

public interface AdminService {

    DashboardResponse getDashboard();

    List<DeliveryResponse> getDeliveries();

    List<BookingResponse> getAllBookingsForAdmin();

    DeliveryResponse resolveDelivery(String deliveryId, ResolveDeliveryRequest request);

    List<ReportResponse> getReports();

    List<UserResponse> getUsers();

    List<HubResponse> getHubs();

    HubResponse createHub(CreateHubRequest request);

    HubResponse updateHubStatus(String hubId, UpdateHubStatusRequest request);

    HubCoverageResponse getHubCoverage();

    HubAvailabilityResponse getHubAvailability(String state);
}
