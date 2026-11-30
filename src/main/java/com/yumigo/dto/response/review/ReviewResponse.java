package com.yumigo.dto.response.review;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long orderId,
        Long restaurantId,
        String customerName,
        int rating,
        String comment,
        LocalDateTime createdAt
) {}
