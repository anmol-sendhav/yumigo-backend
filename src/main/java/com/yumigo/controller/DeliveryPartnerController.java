package com.yumigo.controller;

import com.yumigo.dto.response.delivery.DeliveryResponse;
import com.yumigo.security.CustomUserDetails;
import com.yumigo.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/deliveries")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DELIVERY_PARTNER')")
public class DeliveryPartnerController {

    private final DeliveryService deliveryService;

    @GetMapping("/my")
    public ResponseEntity<List<DeliveryResponse>> getMyDeliveries(@AuthenticationPrincipal CustomUserDetails principal){
        return ResponseEntity.ok(deliveryService.getMyDeliveries(principal.getId()));
    }

    @PatchMapping("/{deliveryId}/pickup")
    public ResponseEntity<DeliveryResponse> pickupDelivery(@PathVariable Long deliveryId,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(deliveryService.pickupDelivery(deliveryId, principal.getId()));
    }

    @PatchMapping("/{deliveryId}/complete")
    public ResponseEntity<DeliveryResponse> completeDelivery(@PathVariable Long deliveryId,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(deliveryService.completeDelivery(deliveryId, principal.getId()));
    }
}