
package com.yumigo.dto.response.delivery;

import java.time.LocalDateTime;

public record DeliveryResponse(

        Long deliveryId,
        Long orderId,
        String orderNumber,
        Long deliveryPartnerId,
        Long partnerUserId,
        String partnerName,
        LocalDateTime assignedAt,
        LocalDateTime pickedUpAt,
        LocalDateTime deliveredAt

) {}
