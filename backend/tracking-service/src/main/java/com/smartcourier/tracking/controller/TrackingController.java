package com.smartcourier.tracking.controller;

import com.smartcourier.tracking.dto.DeliveryProofResponse;
import com.smartcourier.tracking.dto.DocumentFileResponse;
import com.smartcourier.tracking.dto.DocumentResponse;
import com.smartcourier.tracking.dto.TrackingResponse;
import com.smartcourier.tracking.service.TrackingService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/tracking")
public class TrackingController {

    private final TrackingService trackingService;

    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping("/{trackingNumber}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public TrackingResponse getTrackingByNumber(@PathVariable String trackingNumber) {
        return trackingService.getTrackingByNumber(trackingNumber);
    }

    @PostMapping("/documents/upload")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    public DocumentResponse uploadDocument(
            @RequestParam String deliveryId,
            @RequestParam(defaultValue = "GENERAL_DOCUMENT") String documentType,
            @RequestPart("file") MultipartFile file
    ) {
        return trackingService.uploadDocument(deliveryId, documentType, file);
    }

    @GetMapping("/{id}/proof")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public DeliveryProofResponse getDeliveryProof(@PathVariable("id") String deliveryId) {
        return trackingService.getProof(deliveryId);
    }

    @GetMapping("/{id}/documents")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public List<DocumentFileResponse> getDocuments(@PathVariable("id") String deliveryId) {
        return trackingService.getDocuments(deliveryId);
    }
}
