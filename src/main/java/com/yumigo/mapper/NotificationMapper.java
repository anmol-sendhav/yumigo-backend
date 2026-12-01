package com.yumigo.mapper;

import com.yumigo.dto.response.notification.NotificationResponse;
import com.yumigo.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(n.getId(), n.getUserId(), n.getOrderId(), n.getTitle(),
                n.getMessage(), n.getNotificationType(), n.getIsRead(), n.getCreatedAt());
    }
}
