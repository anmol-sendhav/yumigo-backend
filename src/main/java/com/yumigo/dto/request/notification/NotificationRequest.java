package com.yumigo.dto.request.notification;

import com.yumigo.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotificationRequest(
        Long userId,
        Long orderId,
        @NotBlank
        @Size(max = 100)
         String title,
        @NotBlank
        @Size(max = 500)
        String message,
        @NotNull NotificationType notificationType
) {
}
