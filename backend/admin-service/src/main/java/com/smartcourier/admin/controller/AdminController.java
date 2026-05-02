package com.smartcourier.admin.controller;

import com.smartcourier.admin.dto.BookingResponse;
import com.smartcourier.admin.dto.CreateHubRequest;
import com.smartcourier.admin.dto.DashboardResponse;
import com.smartcourier.admin.dto.DeliveryResponse;
import com.smartcourier.admin.dto.HubAvailabilityResponse;
import com.smartcourier.admin.dto.HubCoverageResponse;
import com.smartcourier.admin.dto.HubResponse;
import com.smartcourier.admin.dto.ReportResponse;
import com.smartcourier.admin.dto.ResolveDeliveryRequest;
import com.smartcourier.admin.dto.UpdateHubStatusRequest;
import com.smartcourier.admin.dto.UserResponse;
import com.smartcourier.admin.exception.ApiException;
import com.smartcourier.admin.service.AdminService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final String internalToken;

    public AdminController(AdminService adminService, @Value("${app.internal-token}") String internalToken) {
        this.adminService = adminService;
        this.internalToken = internalToken;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public DashboardResponse getDashboard() {
        return adminService.getDashboard();
    }

    @GetMapping("/deliveries")
    @PreAuthorize("hasRole('ADMIN')")
    public List<DeliveryResponse> getDeliveries() {
        return adminService.getDeliveries();
    }

    @GetMapping("/bookings")
    @PreAuthorize("hasRole('ADMIN')")
    public List<BookingResponse> getBookings() {
        return adminService.getAllBookingsForAdmin();
    }

    @PutMapping("/deliveries/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public DeliveryResponse resolveDelivery(@PathVariable String id, @Valid @RequestBody ResolveDeliveryRequest request) {
        return adminService.resolveDelivery(id, request);
    }

    @GetMapping("/reports")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ReportResponse> getReports() {
        return adminService.getReports();
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getUsers() {
        return adminService.getUsers();
    }

    @GetMapping("/hubs")
    @PreAuthorize("hasRole('ADMIN')")
    public List<HubResponse> getHubs() {
        return adminService.getHubs();
    }

    @PostMapping("/hubs")
    @PreAuthorize("hasRole('ADMIN')")
    public HubResponse createHub(@Valid @RequestBody CreateHubRequest request) {
        return adminService.createHub(request);
    }

    @PutMapping("/hubs/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public HubResponse updateHubStatus(@PathVariable String id, @Valid @RequestBody UpdateHubStatusRequest request) {
        return adminService.updateHubStatus(id, request);
    }

    @GetMapping("/hubs/coverage")
    @PreAuthorize("isAuthenticated()")
    public HubCoverageResponse getHubCoverage() {
        return adminService.getHubCoverage();
    }

    @GetMapping("/internal/hubs/state/{state}")
    public HubAvailabilityResponse getHubAvailability(
            @PathVariable String state,
            @RequestHeader("X-Internal-Token") String token
    ) {
        validateInternalToken(token);
        return adminService.getHubAvailability(state);
    }

    private void validateInternalToken(String token) {
        if (!internalToken.equals(token)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid internal token");
        }
    }
}
