package com.yumigo.dto.response.notification;

import com.yumigo.enums.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long userId,
        Long orderId,
        String title,
        String message,
        NotificationType notificationType,
        Boolean isRead,
        LocalDateTime createdAt
) {
}
