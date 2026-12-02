package com.yumigo.service;

import com.yumigo.dto.request.delivery.AssignDeliveryRequest;
import com.yumigo.dto.response.delivery.DeliveryResponse;

public interface DeliveryService {

    DeliveryResponse assignDelivery(Long orderId, AssignDeliveryRequest request);

}

