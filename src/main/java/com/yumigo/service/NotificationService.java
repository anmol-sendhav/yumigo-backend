package com.yumigo.service;

import com.yumigo.dto.common.PageResponse;
import com.yumigo.dto.response.notification.NotificationResponse;
import com.yumigo.dto.response.notification.UnreadCountResponse;
import com.yumigo.enums.NotificationType;


public interface NotificationService {
    void notifyUser(Long userId, Long orderId, NotificationType type, String title, String message);
    PageResponse<NotificationResponse> getMyNotifications(Long userId, boolean unreadOnly, int page, int size);
    UnreadCountResponse getUnreadCount(Long userId);
    NotificationResponse markAsRead(Long userId, Long notificationId);
    void markAllAsRead(Long userId);
    void delete(Long userId, Long notificationId);
}