package com.smartcourier.tracking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.smartcourier.tracking.entity.TrackingEvent;
import com.smartcourier.tracking.entity.DeliveryStatus;
import com.smartcourier.tracking.repository.DeliveryProofRepository;
import com.smartcourier.tracking.repository.DocumentRepository;
import com.smartcourier.tracking.repository.TrackingEventRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

class TrackingServiceImplTest {

    @Mock
    private TrackingEventRepository trackingEventRepository;

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private DeliveryProofRepository deliveryProofRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    private TrackingServiceImpl trackingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        trackingService = new TrackingServiceImpl(
                trackingEventRepository,
                documentRepository,
                deliveryProofRepository,
                rabbitTemplate,
                "target/test-uploads"
        );
    }

    @Test
    void getTrackingByNumberShouldReturnCurrentStatus() {
        when(trackingEventRepository.findByTrackingNumberOrderByEventTimeAsc("SC-123"))
                .thenReturn(List.of(
                        TrackingEvent.builder()
                                .id("t1")
                                .deliveryId("d1")
                                .trackingNumber("SC-123")
                                .status(DeliveryStatus.BOOKED)
                                .location("Origin hub")
                                .description("Booked")
                                .eventTime(LocalDateTime.now())
                                .build()
                ));
        when(documentRepository.findByDeliveryIdOrderByUploadedAtDesc("d1")).thenReturn(List.of());

        assertThat(trackingService.getTrackingByNumber("SC-123").currentStatus()).isEqualTo(DeliveryStatus.BOOKED);
    }
}
