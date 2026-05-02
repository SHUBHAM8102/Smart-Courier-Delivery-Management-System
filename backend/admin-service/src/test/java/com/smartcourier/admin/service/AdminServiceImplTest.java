package com.smartcourier.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.smartcourier.admin.client.AuthClient;
import com.smartcourier.admin.client.DeliveryClient;
import com.smartcourier.admin.dto.DeliveryResponse;
import com.smartcourier.admin.dto.UserResponse;
import com.smartcourier.admin.entity.DeliveryStatus;
import com.smartcourier.admin.repository.HubRepository;
import com.smartcourier.admin.repository.ReportSnapshotRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class AdminServiceImplTest {

    @Mock
    private AuthClient authClient;

    @Mock
    private DeliveryClient deliveryClient;

    @Mock
    private HubRepository hubRepository;

    @Mock
    private ReportSnapshotRepository reportSnapshotRepository;

    private AdminServiceImpl adminService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        adminService = new AdminServiceImpl(authClient, deliveryClient, hubRepository, reportSnapshotRepository);
    }

    @Test
    void getDashboardShouldAggregateMetrics() {
        when(deliveryClient.getAllDeliveries()).thenReturn(List.of(
                new DeliveryResponse("d1", "u1", "SC-1", DeliveryStatus.DELIVERED, "Express", "", BigDecimal.valueOf(187), null, null, null, null, null, null, LocalDateTime.now(), LocalDateTime.now()),
                new DeliveryResponse("d2", "u2", "SC-2", DeliveryStatus.DELAYED, "Standard", "", BigDecimal.valueOf(117), null, null, null, null, null, null, LocalDateTime.now(), LocalDateTime.now())
        ));
        when(authClient.getUsers()).thenReturn(List.of(
                new UserResponse("u1", "Jane", "jane@example.com", "CUSTOMER", true, LocalDateTime.now())
        ));
        when(hubRepository.count()).thenReturn(3L);

        assertThat(adminService.getDashboard().totalDeliveries()).isEqualTo(2);
        assertThat(adminService.getDashboard().delayedCount()).isEqualTo(1);
    }
}
