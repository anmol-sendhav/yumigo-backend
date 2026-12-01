package com.yumigo.mapper;

import com.yumigo.dto.request.notification.NotificationRequest;
import com.yumigo.dto.response.notification.NotificationResponse;
import com.yumigo.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public Notification toEntity(NotificationRequest request) {

        Notification notification = new Notification();
        notification.setUserId(request.userId());
        notification.setOrderId(request.orderId());
        notification.setTitle(request.title());
        notification.setMessage(request.message());
        notification.setNotificationType(request.notificationType());
        notification.setIsRead(false);
        return notification;
    }

    public NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getUserId(),
                notification.getOrderId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getNotificationType(),
                notification.getIsRead(),
                notification.getCreatedAt()
        );
    }
}
