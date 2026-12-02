package com.yumigo.dto.request.delivery;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignDeliveryRequest(

        @NotNull(message = "Delivery partner ID is required")
        @Positive(message = "Delivery partner ID must be positive")
        Long deliveryPartnerId

) {}

