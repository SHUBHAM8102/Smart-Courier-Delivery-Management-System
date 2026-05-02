package com.smartcourier.delivery.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.smartcourier.delivery.client.AdminHubClient;
import com.smartcourier.delivery.dto.AddressDto;
import com.smartcourier.delivery.dto.CreateDeliveryRequest;
import com.smartcourier.delivery.dto.HubAvailabilityResponse;
import com.smartcourier.delivery.dto.PackageDetailsDto;
import com.smartcourier.delivery.entity.Address;
import com.smartcourier.delivery.entity.Delivery;
import com.smartcourier.delivery.entity.DeliveryStatus;
import com.smartcourier.delivery.entity.PackageDetails;
import com.smartcourier.delivery.mapper.DeliveryMapper;
import com.smartcourier.delivery.repository.DeliveryRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

class DeliveryServiceImplTest {

    @Mock
    private DeliveryRepository deliveryRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private AdminHubClient adminHubClient;

    private DeliveryMapper deliveryMapper;
    private DeliveryServiceImpl deliveryService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        deliveryMapper = Mappers.getMapper(DeliveryMapper.class);
        deliveryService = new DeliveryServiceImpl(deliveryRepository, deliveryMapper, rabbitTemplate, adminHubClient);
    }

    @Test
    void createDeliveryShouldPublishEvent() {
        CreateDeliveryRequest request = new CreateDeliveryRequest(
                "Express",
                "Fragile",
                new AddressDto("Alice", "1111111111", "Street 1", "", "Delhi", "Delhi", "110001", "India"),
                new AddressDto("Bob", "2222222222", "Street 2", "", "Mumbai", "MH", "400001", "India"),
                new PackageDetailsDto("Documents", 1.2, 20, 10, 5, BigDecimal.valueOf(500))
        );

        Delivery saved = Delivery.builder()
                .id("d1")
                .customerId("u1")
                .trackingNumber("SC-12345678")
                .status(DeliveryStatus.BOOKED)
                .serviceType("Express")
                .specialInstructions("Fragile")
                .pickupAddress(Address.builder().contactName("Alice").build())
                .dropAddress(Address.builder().contactName("Bob").build())
                .packageDetails(PackageDetails.builder().itemDescription("Documents").build())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(deliveryRepository.saveAndFlush(any(Delivery.class))).thenReturn(saved);
        when(adminHubClient.getHubAvailability(anyString()))
                .thenReturn(new HubAvailabilityResponse(true, "Delhi", "Delhi Central Hub", "Delhi"));

        assertThat(deliveryService.createDelivery("u1", request).id()).isEqualTo("d1");
        verify(rabbitTemplate).convertAndSend(eq("smartcourier.exchange"), eq("delivery.created"), any(Object.class));
    }
}
