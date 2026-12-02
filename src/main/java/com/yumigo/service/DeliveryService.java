package com.yumigo.service;

import com.yumigo.dto.request.delivery.AssignDeliveryRequest;
import com.yumigo.dto.response.delivery.DeliveryResponse;

import java.util.List;

public interface DeliveryService {

    DeliveryResponse assignDelivery(Long orderId, AssignDeliveryRequest request);

    List<DeliveryResponse> getMyDeliveries(Long userId);

    DeliveryResponse pickupDelivery(Long deliveryId, Long userId);

    DeliveryResponse completeDelivery(Long deliveryId, Long userId);
}

