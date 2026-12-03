package com.yumigo.service.impl;

import tools.jackson.databind.ObjectMapper;
import com.yumigo.entity.Delivery;
import com.yumigo.dto.response.location.LocationResponse;
import com.yumigo.dto.request.location.LocationUpdateRequest;
import com.yumigo.service.LocationService;
import com.yumigo.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {

    private final DeliveryRepository deliveryRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public LocationResponse updateLocation(Long partnerId, LocationUpdateRequest request) {

        Delivery delivery = deliveryRepository.findByIdAndPartner_Id(request.deliveryId(),partnerId)
        .orElseThrow(() -> new IllegalArgumentException("Delivery not found or not assigned to this partner"));

        if (delivery.getPickedUpAt() == null) {
            throw new IllegalStateException("Location tracking starts after order pickup");
        }

        if (delivery.getDeliveredAt() != null) {
            throw new IllegalStateException("Delivery is already completed");
        }

        LocationResponse response = LocationResponse.builder()
                .deliveryId(request.deliveryId())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .updatedAt(LocalDateTime.now())
                .build();

        try {
            String key = "yumigo:delivery:" + request.deliveryId() + ":location";

            String value = objectMapper.writeValueAsString(response);

            redisTemplate.opsForValue().set(key, value, Duration.ofMinutes(30));
            messagingTemplate.convertAndSend("/topic/delivery/" + request.deliveryId(), response);

        } catch (Exception ex) {
            throw new RuntimeException("Failed to process delivery location", ex);
        }
        return response;
    }

    @Override
    public LocationResponse getLatestLocation(Long deliveryId) {

        String key = "yumigo:delivery:" + deliveryId + ":location";
        String value = redisTemplate.opsForValue().get(key);

        if (value == null) {
            throw new IllegalArgumentException("Location not found");
        }

        try {
            return objectMapper.readValue(value, LocationResponse.class);
        } catch (Exception ex) {
            throw new RuntimeException("Failed to read delivery location", ex);
        }
    }
}
