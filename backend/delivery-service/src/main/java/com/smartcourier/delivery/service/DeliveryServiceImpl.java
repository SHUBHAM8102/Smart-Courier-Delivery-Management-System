package com.smartcourier.delivery.service;

import com.smartcourier.delivery.client.AdminHubClient;
import com.smartcourier.delivery.config.DateTimeConfig;
import com.smartcourier.delivery.config.RabbitMqConfig;
import com.smartcourier.delivery.dto.AddressDto;
import com.smartcourier.delivery.dto.CreateDeliveryRequest;
import com.smartcourier.delivery.dto.DeliveryCreatedEvent;
import com.smartcourier.delivery.dto.DeliveryResponse;
import com.smartcourier.delivery.dto.DeliveryStatusChangedEvent;
import com.smartcourier.delivery.dto.DeliveryStatusUpdateRequest;
import com.smartcourier.delivery.dto.HubAvailabilityResponse;
import com.smartcourier.delivery.entity.Address;
import com.smartcourier.delivery.entity.Delivery;
import com.smartcourier.delivery.entity.DeliveryStatus;
import com.smartcourier.delivery.exception.ApiException;
import com.smartcourier.delivery.mapper.DeliveryMapper;
import com.smartcourier.delivery.repository.DeliveryRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final DeliveryMapper deliveryMapper;
    private final RabbitTemplate rabbitTemplate;
    private final AdminHubClient adminHubClient;

    public DeliveryServiceImpl(
            DeliveryRepository deliveryRepository,
            DeliveryMapper deliveryMapper,
            RabbitTemplate rabbitTemplate,
            AdminHubClient adminHubClient
    ) {
        this.deliveryRepository = deliveryRepository;
        this.deliveryMapper = deliveryMapper;
        this.rabbitTemplate = rabbitTemplate;
        this.adminHubClient = adminHubClient;
    }

    @Override
    public DeliveryResponse createDelivery(String customerId, CreateDeliveryRequest request) {
        HubAvailabilityResponse pickupHub = requireServiceableState("pickup", request.pickupAddress().state());
        HubAvailabilityResponse destinationHub = requireServiceableState("destination", request.dropAddress().state());
        String originWarehouse = warehouseName(request.pickupAddress(), pickupHub);
        String destinationWarehouse = warehouseName(request.dropAddress(), destinationHub);

        Delivery delivery = Delivery.builder()
                .customerId(customerId)
                .trackingNumber(generateTrackingNumber())
                .serviceType(request.serviceType())
                .specialInstructions(request.specialInstructions())
                .deliveryPrice(calculateDeliveryPrice(request))
                .originWarehouse(originWarehouse)
                .destinationWarehouse(destinationWarehouse)
                .currentWarehouse(originWarehouse)
                .pickupAddress(deliveryMapper.toAddress(request.pickupAddress()))
                .dropAddress(deliveryMapper.toAddress(request.dropAddress()))
                .packageDetails(deliveryMapper.toPackageDetails(request.packageDetails()))
                .build();

        Delivery savedDelivery = deliveryRepository.saveAndFlush(delivery);
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.EXCHANGE,
                RabbitMqConfig.DELIVERY_CREATED_ROUTING_KEY,
                new DeliveryCreatedEvent(
                        savedDelivery.getId(),
                        savedDelivery.getCustomerId(),
                        savedDelivery.getTrackingNumber(),
                        savedDelivery.getStatus(),
                        savedDelivery.getOriginWarehouse(),
                        savedDelivery.getDestinationWarehouse(),
                        savedDelivery.getCurrentWarehouse(),
                        DateTimeConfig.nowInIst()
                )
        );
        return deliveryMapper.toResponse(savedDelivery);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryResponse> getMyDeliveries(String customerId) {
        return deliveryRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(deliveryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryResponse> getAllDeliveries() {
        return deliveryRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(deliveryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryResponse getDeliveryById(String deliveryId, String requesterId, boolean adminRequest) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Delivery not found"));

        if (!adminRequest && !delivery.getCustomerId().equals(requesterId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot access this delivery");
        }
        return deliveryMapper.toResponse(delivery);
    }

    @Override
    public DeliveryResponse updateStatus(String deliveryId, DeliveryStatusUpdateRequest request) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Delivery not found"));

        if (delivery.getStatus() == DeliveryStatus.DELIVERED) {
            throw new ApiException(HttpStatus.CONFLICT, "Delivered deliveries cannot be changed");
        }

        delivery.setStatus(request.status());
        delivery.setSpecialInstructions(request.note());
        delivery.setCurrentWarehouse(resolveCurrentWarehouse(delivery, request));
        Delivery savedDelivery = deliveryRepository.saveAndFlush(delivery);
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.EXCHANGE,
                RabbitMqConfig.DELIVERY_STATUS_UPDATED_ROUTING_KEY,
                new DeliveryStatusChangedEvent(
                        savedDelivery.getId(),
                        savedDelivery.getTrackingNumber(),
                        savedDelivery.getStatus(),
                        request.note(),
                        savedDelivery.getCurrentWarehouse(),
                        DateTimeConfig.nowInIst()
                )
        );
        return deliveryMapper.toResponse(savedDelivery);
    }

    private String generateTrackingNumber() {
        return "SC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private HubAvailabilityResponse requireServiceableState(String label, String state) {
        HubAvailabilityResponse availability = adminHubClient.getHubAvailability(state);
        if (availability == null || !availability.serviceable()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "We are coming soon to " + state + ". Please choose a registered " + label + " hub state."
            );
        }
        return availability;
    }

    private String warehouseName(AddressDto address, HubAvailabilityResponse hub) {
        if (hasText(hub.hubName())) {
            return hub.hubName() + " (" + hub.city() + ", " + hub.state() + ")";
        }
        return address.city() + ", " + address.state() + " Hub";
    }

    private String resolveCurrentWarehouse(Delivery delivery, DeliveryStatusUpdateRequest request) {
        if (request.status() == DeliveryStatus.RETURNED) {
            return originWarehouse(delivery);
        }
        if (hasText(request.currentWarehouse())) {
            return request.currentWarehouse().trim();
        }
        if (request.status() == DeliveryStatus.OUT_FOR_DELIVERY || request.status() == DeliveryStatus.DELIVERED) {
            return destinationWarehouse(delivery);
        }
        if (hasText(delivery.getCurrentWarehouse())) {
            return delivery.getCurrentWarehouse();
        }
        return originWarehouse(delivery);
    }

    private String originWarehouse(Delivery delivery) {
        if (hasText(delivery.getOriginWarehouse())) {
            return delivery.getOriginWarehouse();
        }
        return warehouseName(delivery.getPickupAddress(), "Origin hub");
    }

    private String destinationWarehouse(Delivery delivery) {
        if (hasText(delivery.getDestinationWarehouse())) {
            return delivery.getDestinationWarehouse();
        }
        return warehouseName(delivery.getDropAddress(), "Destination hub");
    }

    private String warehouseName(Address address, String fallback) {
        if (address == null) {
            return fallback;
        }
        String city = hasText(address.getCity()) ? address.getCity().trim() : "";
        String state = hasText(address.getState()) ? address.getState().trim() : "";
        String joined = (city + (city.isEmpty() || state.isEmpty() ? "" : ", ") + state).trim();
        return joined.isEmpty() ? fallback : joined + " Hub";
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private BigDecimal calculateDeliveryPrice(CreateDeliveryRequest request) {
        PriceRate rate = PriceRate.from(request.serviceType());
        double weight = request.packageDetails().weightKg();
        double volumetricWeight = request.packageDetails().lengthCm()
                * request.packageDetails().widthCm()
                * request.packageDetails().heightCm()
                / 5000;
        double chargeableWeight = Math.max(Math.max(weight, volumetricWeight), 1);
        BigDecimal weightCharge = BigDecimal.valueOf(chargeableWeight).multiply(BigDecimal.valueOf(rate.perKg()));
        BigDecimal protectionFee = request.packageDetails().declaredValue()
                .multiply(BigDecimal.valueOf(0.01))
                .setScale(0, RoundingMode.CEILING);

        return BigDecimal.valueOf(rate.base())
                .add(weightCharge)
                .add(protectionFee)
                .setScale(0, RoundingMode.HALF_UP);
    }

    private record PriceRate(int base, int perKg) {
        static PriceRate from(String serviceType) {
            String normalized = serviceType.trim().toUpperCase(Locale.ROOT);
            return switch (normalized) {
                case "STANDARD" -> new PriceRate(89, 18);
                case "SAME DAY" -> new PriceRate(249, 45);
                default -> new PriceRate(149, 28);
            };
        }
    }
}
