package com.yumigo.controller;

import com.yumigo.entity.DeliveryPartner;
import com.yumigo.dto.request.location.LocationUpdateRequest;
import com.yumigo.dto.response.location.LocationResponse;
import com.yumigo.service.LocationService;
import com.yumigo.repository.DeliveryPartnerRepository;
import com.yumigo.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/delivery/location")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;
    private final DeliveryPartnerRepository partnerRepository;

    @PostMapping
    public ResponseEntity<LocationResponse> updateLocation(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody LocationUpdateRequest request) {

        DeliveryPartner partner = partnerRepository.findByUser_Id(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Delivery partner not found"));

        LocationResponse response = locationService.updateLocation(
                partner.getId(), request);

        return ResponseEntity.ok(response);
    }
}
