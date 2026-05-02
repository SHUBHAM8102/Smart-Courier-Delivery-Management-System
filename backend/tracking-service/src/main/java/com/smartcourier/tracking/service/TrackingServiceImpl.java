package com.smartcourier.tracking.service;

import com.smartcourier.tracking.config.RabbitMqConfig;
import com.smartcourier.tracking.dto.DeliveryCreatedEvent;
import com.smartcourier.tracking.dto.DeliveryProofResponse;
import com.smartcourier.tracking.dto.DeliveryStatusChangedEvent;
import com.smartcourier.tracking.dto.DocumentFileResponse;
import com.smartcourier.tracking.dto.DocumentResponse;
import com.smartcourier.tracking.dto.TrackingEventResponse;
import com.smartcourier.tracking.dto.TrackingResponse;
import com.smartcourier.tracking.dto.TrackingUpdatedEvent;
import com.smartcourier.tracking.entity.DeliveryProof;
import com.smartcourier.tracking.entity.DeliveryStatus;
import com.smartcourier.tracking.entity.Document;
import com.smartcourier.tracking.entity.TrackingEvent;
import com.smartcourier.tracking.exception.ApiException;
import com.smartcourier.tracking.repository.DeliveryProofRepository;
import com.smartcourier.tracking.repository.DocumentRepository;
import com.smartcourier.tracking.repository.TrackingEventRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class TrackingServiceImpl implements TrackingService {

    private final TrackingEventRepository trackingEventRepository;
    private final DocumentRepository documentRepository;
    private final DeliveryProofRepository deliveryProofRepository;
    private final RabbitTemplate rabbitTemplate;
    private final Path uploadRoot;

    public TrackingServiceImpl(
            TrackingEventRepository trackingEventRepository,
            DocumentRepository documentRepository,
            DeliveryProofRepository deliveryProofRepository,
            RabbitTemplate rabbitTemplate,
            @Value("${app.upload-dir:uploads/tracking-service}") String uploadDir
    ) {
        this.trackingEventRepository = trackingEventRepository;
        this.documentRepository = documentRepository;
        this.deliveryProofRepository = deliveryProofRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    @Transactional(readOnly = true)
    public TrackingResponse getTrackingByNumber(String trackingNumber) {
        List<TrackingEvent> events = trackingEventRepository.findByTrackingNumberOrderByEventTimeAsc(trackingNumber);
        if (events.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Tracking record not found");
        }

        String deliveryId = events.get(0).getDeliveryId();
        return new TrackingResponse(
                deliveryId,
                trackingNumber,
                events.get(events.size() - 1).getStatus(),
                events.get(events.size() - 1).getLocation(),
                events.stream().map(this::toEventResponse).toList(),
                documentRepository.findByDeliveryIdOrderByUploadedAtDesc(deliveryId).stream()
                        .map(this::toDocumentResponse)
                        .toList()
        );
    }

    @Override
    public DocumentResponse uploadDocument(String deliveryId, String documentType, MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Please choose a file to upload");
            }
            String resolvedDeliveryId = resolveDeliveryId(deliveryId);
            byte[] fileBytes = file.getBytes();
            Path storedPath = storeFile(resolvedDeliveryId, documentType, file.getOriginalFilename(), fileBytes);
            Document document = documentRepository.saveAndFlush(Document.builder()
                    .deliveryId(resolvedDeliveryId)
                    .fileName(file.getOriginalFilename())
                    .contentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType())
                    .documentType(documentType)
                    .content(new byte[0])
                    .storagePath(storedPath.toString())
                    .build());

            if ("DELIVERY_PROOF".equalsIgnoreCase(documentType)) {
                deliveryProofRepository.findByDeliveryId(deliveryId).ifPresent(deliveryProofRepository::delete);
                deliveryProofRepository.saveAndFlush(DeliveryProof.builder()
                        .deliveryId(deliveryId)
                        .fileName(document.getFileName())
                        .contentType(document.getContentType())
                        .content(new byte[0])
                        .storagePath(storedPath.toString())
                        .build());
            }

            return toDocumentResponse(document);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Could not read uploaded file");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentFileResponse> getDocuments(String deliveryId) {
        return documentRepository.findByDeliveryIdInOrderByUploadedAtDesc(deliveryLookupKeys(deliveryId)).stream()
                .map(this::toDocumentFileResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryProofResponse getProof(String deliveryId) {
        DeliveryProof proof = deliveryProofRepository.findFirstByDeliveryIdInOrderByReceivedAtDesc(deliveryLookupKeys(deliveryId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Delivery proof not found"));
        return new DeliveryProofResponse(
                proof.getDeliveryId(),
                proof.getFileName(),
                proof.getContentType(),
                Base64.getEncoder().encodeToString(readStoredContent(proof.getStoragePath(), proof.getContent())),
                proof.getReceivedAt()
        );
    }

    @RabbitListener(queues = RabbitMqConfig.TRACKING_QUEUE)
    public void handleDeliveryCreated(DeliveryCreatedEvent event) {
        TrackingEvent savedEvent = trackingEventRepository.saveAndFlush(TrackingEvent.builder()
                .deliveryId(event.deliveryId())
                .trackingNumber(event.trackingNumber())
                .status(event.status())
                .location(hasText(event.currentWarehouse()) ? event.currentWarehouse() : "Origin hub")
                .description("Delivery booked and awaiting pickup")
                .eventTime(event.occurredAt())
                .build());

        rabbitTemplate.convertAndSend(
                RabbitMqConfig.EXCHANGE,
                RabbitMqConfig.TRACKING_UPDATED_ROUTING_KEY,
                new TrackingUpdatedEvent(
                        savedEvent.getDeliveryId(),
                        savedEvent.getTrackingNumber(),
                        savedEvent.getStatus(),
                        savedEvent.getLocation(),
                        savedEvent.getDescription(),
                        savedEvent.getEventTime()
                )
        );
    }

    @RabbitListener(queues = RabbitMqConfig.TRACKING_STATUS_QUEUE)
    public void handleDeliveryStatusUpdated(DeliveryStatusChangedEvent event) {
        TrackingEvent savedEvent = trackingEventRepository.saveAndFlush(TrackingEvent.builder()
                .deliveryId(event.deliveryId())
                .trackingNumber(event.trackingNumber())
                .status(event.status())
                .location(hasText(event.currentWarehouse()) ? event.currentWarehouse() : resolveLocation(event.status()))
                .description(event.note())
                .eventTime(event.occurredAt())
                .build());

        rabbitTemplate.convertAndSend(
                RabbitMqConfig.EXCHANGE,
                RabbitMqConfig.TRACKING_UPDATED_ROUTING_KEY,
                new TrackingUpdatedEvent(
                        savedEvent.getDeliveryId(),
                        savedEvent.getTrackingNumber(),
                        savedEvent.getStatus(),
                        savedEvent.getLocation(),
                        savedEvent.getDescription(),
                        savedEvent.getEventTime()
                )
        );
    }

    private String resolveLocation(DeliveryStatus status) {
        return switch (status) {
            case PICKED_UP -> "Pickup completed";
            case IN_TRANSIT -> "Transit hub";
            case OUT_FOR_DELIVERY -> "Last-mile vehicle";
            case DELIVERED -> "Destination address";
            case DELAYED -> "Exception desk";
            case FAILED -> "Delivery attempt zone";
            case RETURNED -> "Return facility";
            case DRAFT, BOOKED -> "Origin hub";
        };
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private TrackingEventResponse toEventResponse(TrackingEvent event) {
        return new TrackingEventResponse(
                event.getId(),
                event.getStatus(),
                event.getLocation(),
                event.getDescription(),
                event.getEventTime()
        );
    }

    private DocumentResponse toDocumentResponse(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getDeliveryId(),
                document.getFileName(),
                document.getContentType(),
                document.getDocumentType(),
                document.getUploadedAt()
        );
    }

    private DocumentFileResponse toDocumentFileResponse(Document document) {
        return new DocumentFileResponse(
                document.getId(),
                document.getDeliveryId(),
                document.getFileName(),
                document.getContentType(),
                document.getDocumentType(),
                Base64.getEncoder().encodeToString(readStoredContent(document.getStoragePath(), document.getContent())),
                document.getUploadedAt()
        );
    }

    private String resolveDeliveryId(String submittedDeliveryId) {
        if (!hasText(submittedDeliveryId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Delivery ID or tracking number is required");
        }
        return trackingEventRepository.findFirstByTrackingNumberOrderByEventTimeDesc(submittedDeliveryId.trim())
                .map(TrackingEvent::getDeliveryId)
                .orElse(submittedDeliveryId.trim());
    }

    private List<String> deliveryLookupKeys(String deliveryId) {
        String normalizedDeliveryId = resolveDeliveryId(deliveryId);
        Set<String> keys = new LinkedHashSet<>();
        keys.add(normalizedDeliveryId);
        keys.add(deliveryId.trim());
        trackingEventRepository.findByDeliveryIdOrderByEventTimeAsc(normalizedDeliveryId).stream()
                .map(TrackingEvent::getTrackingNumber)
                .filter(this::hasText)
                .forEach(keys::add);
        trackingEventRepository.findFirstByTrackingNumberOrderByEventTimeDesc(deliveryId.trim())
                .map(TrackingEvent::getTrackingNumber)
                .filter(this::hasText)
                .ifPresent(keys::add);
        return List.copyOf(keys);
    }

    private Path storeFile(String deliveryId, String documentType, String originalFileName, byte[] fileBytes) {
        try {
            String safeDeliveryId = sanitizePathPart(deliveryId);
            String safeDocumentType = sanitizePathPart(documentType);
            String safeFileName = sanitizeFileName(originalFileName);
            Path deliveryDirectory = uploadRoot.resolve(safeDeliveryId).resolve(safeDocumentType).normalize();
            if (!deliveryDirectory.startsWith(uploadRoot)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid upload path");
            }
            Files.createDirectories(deliveryDirectory);
            Path storedPath = deliveryDirectory.resolve(UUID.randomUUID() + "-" + safeFileName).normalize();
            if (!storedPath.startsWith(deliveryDirectory)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid file name");
            }
            Files.write(storedPath, fileBytes);
            return storedPath;
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save uploaded file");
        }
    }

    private byte[] readStoredContent(String storagePath, byte[] fallbackContent) {
        if (hasText(storagePath)) {
            try {
                Path storedPath = Paths.get(storagePath).toAbsolutePath().normalize();
                if (storedPath.startsWith(uploadRoot) && Files.exists(storedPath)) {
                    return Files.readAllBytes(storedPath);
                }
            } catch (IOException ignored) {
                // Fall back to legacy database content below.
            }
        }
        return fallbackContent == null ? new byte[0] : fallbackContent;
    }

    private String sanitizePathPart(String value) {
        String sanitized = value == null ? "" : value.replaceAll("[^a-zA-Z0-9._-]", "_");
        return sanitized.isBlank() ? "unknown" : sanitized;
    }

    private String sanitizeFileName(String originalFileName) {
        String name = originalFileName == null || originalFileName.isBlank() ? "upload.bin" : originalFileName;
        String justFileName = Paths.get(name).getFileName().toString();
        return justFileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
