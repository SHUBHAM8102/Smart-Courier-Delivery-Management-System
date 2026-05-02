package com.smartcourier.admin.service;

import com.smartcourier.admin.client.AuthClient;
import com.smartcourier.admin.client.DeliveryClient;
import com.smartcourier.admin.config.DateTimeConfig;
import com.smartcourier.admin.dto.AddressDto;
import com.smartcourier.admin.dto.BookingResponse;
import com.smartcourier.admin.dto.CreateHubRequest;
import com.smartcourier.admin.dto.DashboardResponse;
import com.smartcourier.admin.dto.DeliveryResponse;
import com.smartcourier.admin.dto.HubAvailabilityResponse;
import com.smartcourier.admin.dto.HubCoverageResponse;
import com.smartcourier.admin.dto.HubResponse;
import com.smartcourier.admin.dto.ReportResponse;
import com.smartcourier.admin.dto.ResolveDeliveryRequest;
import com.smartcourier.admin.dto.TrackingUpdatedEvent;
import com.smartcourier.admin.dto.UpdateHubStatusRequest;
import com.smartcourier.admin.dto.UserResponse;
import com.smartcourier.admin.entity.DeliveryStatus;
import com.smartcourier.admin.entity.Hub;
import com.smartcourier.admin.entity.ReportSnapshot;
import com.smartcourier.admin.exception.ApiException;
import com.smartcourier.admin.repository.HubRepository;
import com.smartcourier.admin.repository.ReportSnapshotRepository;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminServiceImpl.class);

    private final AuthClient authClient;
    private final DeliveryClient deliveryClient;
    private final HubRepository hubRepository;
    private final ReportSnapshotRepository reportSnapshotRepository;

    public AdminServiceImpl(
            AuthClient authClient,
            DeliveryClient deliveryClient,
            HubRepository hubRepository,
            ReportSnapshotRepository reportSnapshotRepository
    ) {
        this.authClient = authClient;
        this.deliveryClient = deliveryClient;
        this.hubRepository = hubRepository;
        this.reportSnapshotRepository = reportSnapshotRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        List<DeliveryResponse> deliveries = getDeliveries();
        List<UserResponse> users = getUsers();
        return new DashboardResponse(
                deliveries.size(),
                deliveries.stream().filter(delivery -> delivery.status() == DeliveryStatus.DELIVERED).count(),
                deliveries.stream().filter(delivery -> delivery.status() == DeliveryStatus.DELAYED).count(),
                users.stream().filter(UserResponse::active).count(),
                hubRepository.count()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryResponse> getDeliveries() {
        return deliveryClient.getAllDeliveries();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookingsForAdmin() {
        log.info("Admin bookings API hit: fetching all customer bookings");
        List<DeliveryResponse> deliveries = deliveryClient.getAllDeliveries();
        Map<String, UserResponse> usersById = authClient.getUsers().stream()
                .collect(Collectors.toMap(UserResponse::id, Function.identity(), (first, second) -> first));

        return deliveries.stream()
                .map(delivery -> toBookingResponse(delivery, usersById.get(delivery.customerId())))
                .toList();
    }

    @Override
    public DeliveryResponse resolveDelivery(String deliveryId, ResolveDeliveryRequest request) {
        DeliveryResponse response = deliveryClient.updateDeliveryStatus(deliveryId, request);
        reportSnapshotRepository.save(ReportSnapshot.builder()
                .title("Exception Resolved: " + response.trackingNumber())
                .summary("Delivery updated to " + response.status() + " with note: " + request.note())
                .build());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportResponse> getReports() {
        List<DeliveryResponse> deliveries = getDeliveries();
        if (reportSnapshotRepository.count() == 0) {
            reportSnapshotRepository.save(ReportSnapshot.builder()
                    .title("Network Health Snapshot")
                    .summary("Total deliveries: " + deliveries.size() + ", delivered: " +
                            deliveries.stream().filter(delivery -> delivery.status() == DeliveryStatus.DELIVERED).count())
                    .build());
        }
        return reportSnapshotRepository.findAllByOrderByGeneratedAtDesc().stream()
                .map(report -> new ReportResponse(report.getId(), report.getTitle(), report.getSummary(), report.getGeneratedAt()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getUsers() {
        return authClient.getUsers();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HubResponse> getHubs() {
        return hubRepository.findAllByOrderByCityAsc().stream()
                .map(this::toHubResponse)
                .toList();
    }

    @Override
    public HubResponse createHub(CreateHubRequest request) {
        Hub hub = hubRepository.save(Hub.builder()
                .name(request.name().trim())
                .city(request.city().trim())
                .state(normalizeState(request.state()))
                .managerName(request.managerName().trim())
                .active(true)
                .build());
        return toHubResponse(hub);
    }

    @Override
    public HubResponse updateHubStatus(String hubId, UpdateHubStatusRequest request) {
        Hub hub = hubRepository.findById(hubId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Hub not found"));
        hub.setActive(request.active());
        return toHubResponse(hubRepository.save(hub));
    }

    @Override
    @Transactional(readOnly = true)
    public HubCoverageResponse getHubCoverage() {
        List<String> states = hubRepository.findAllByActiveTrueOrderByStateAscCityAsc().stream()
                .map(Hub::getState)
                .distinct()
                .toList();
        return new HubCoverageResponse(states);
    }

    @Override
    @Transactional(readOnly = true)
    public HubAvailabilityResponse getHubAvailability(String state) {
        String normalizedState = normalizeState(state);
        return hubRepository.findFirstByStateIgnoreCaseAndActiveTrueOrderByCityAsc(normalizedState)
                .map(hub -> new HubAvailabilityResponse(true, hub.getState(), hub.getName(), hub.getCity()))
                .orElseGet(() -> new HubAvailabilityResponse(false, normalizedState, null, null));
    }

    @RabbitListener(queues = "admin.notifications.queue")
    public void consumeTrackingUpdate(TrackingUpdatedEvent event) {
        log.info("Notification simulation: delivery {} is now {} at {} - {}",
                event.trackingNumber(), event.status(), event.location(), event.description());
    }

    private HubResponse toHubResponse(Hub hub) {
        return new HubResponse(hub.getId(), hub.getName(), hub.getCity(), hub.getState(), hub.getManagerName(), hub.isActive());
    }

    private BookingResponse toBookingResponse(DeliveryResponse delivery, UserResponse customer) {
        return new BookingResponse(
                delivery.id(),
                delivery.customerId(),
                customer == null ? "Unknown customer" : customer.fullName(),
                customer == null ? "Unknown email" : customer.email(),
                delivery.trackingNumber(),
                formatAddress(delivery.pickupAddress()),
                formatAddress(delivery.dropAddress()),
                delivery.status(),
                formatIstDateTime(delivery.createdAt()),
                delivery.currentWarehouse()
        );
    }

    private String formatAddress(AddressDto address) {
        if (address == null) {
            return "Address not available";
        }
        return List.of(
                        address.contactName(),
                        address.line1(),
                        address.line2(),
                        address.city(),
                        address.state(),
                        address.postalCode(),
                        address.country()
                ).stream()
                .filter(this::hasText)
                .map(String::trim)
                .collect(Collectors.joining(", "));
    }

    private String formatIstDateTime(java.time.LocalDateTime value) {
        return value == null ? "N/A" : DateTimeConfig.RESPONSE_FORMATTER.format(value) + " IST";
    }

    private String normalizeState(String state) {
        String trimmed = state == null ? "" : state.trim();
        if (trimmed.isEmpty()) {
            return trimmed;
        }
        String[] words = trimmed.toLowerCase(Locale.ROOT).split("\\s+");
        StringBuilder normalized = new StringBuilder();
        for (String word : words) {
            if (normalized.length() > 0) {
                normalized.append(' ');
            }
            normalized.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return normalized.toString();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
