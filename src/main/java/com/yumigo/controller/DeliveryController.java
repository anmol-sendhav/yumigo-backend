package com.yumigo.controller;

import com.yumigo.dto.request.delivery.AssignDeliveryRequest;
import com.yumigo.dto.response.delivery.DeliveryResponse;
import com.yumigo.service.DeliveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping("/{orderId}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DeliveryResponse> assignDelivery(@PathVariable Long orderId,
            @Valid @RequestBody AssignDeliveryRequest request) {
        DeliveryResponse response = deliveryService.assignDelivery(orderId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}