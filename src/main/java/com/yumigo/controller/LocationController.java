package com.yumigo.controller;

import com.yumigo.entity.DeliveryPartner;
import com.yumigo.dto.request.location.LocationUpdateRequest;
import com.yumigo.dto.response.location.LocationResponse;
import com.yumigo.exception.ForbiddenException;
import com.yumigo.repository.DeliveryRepository;
import com.yumigo.service.LocationService;
import com.yumigo.repository.DeliveryPartnerRepository;
import com.yumigo.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/delivery/location")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DELIVERY_PARTNER')")
public class LocationController {

    private final LocationService locationService;
    private final DeliveryPartnerRepository partnerRepository;
    private final DeliveryRepository deliveryRepository;

    @PostMapping
    @PreAuthorize("hasRole('DELIVERY_PARTNER')")
    public ResponseEntity<LocationResponse> updateLocation(@AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody LocationUpdateRequest request) {

        DeliveryPartner partner = partnerRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Delivery partner not found"));

        LocationResponse response = locationService.updateLocation(partner.getId(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{deliveryId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<LocationResponse> getLatestLocation(@PathVariable Long deliveryId,
            @AuthenticationPrincipal CustomUserDetails user) {

        boolean isOwner = deliveryRepository.existsByIdAndOrder_Customer_Id(deliveryId, user.getId());

        if (!isOwner) {
            throw new ForbiddenException("You are not authorized to track this delivery");
        }
        return ResponseEntity.ok(locationService.getLatestLocation(deliveryId));
    }
}
