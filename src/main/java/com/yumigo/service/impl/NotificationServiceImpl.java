package com.yumigo.service.impl;

import com.yumigo.dto.request.notification.NotificationRequest;
import com.yumigo.dto.response.notification.NotificationResponse;
import com.yumigo.entity.Notification;
import com.yumigo.exception.NotificationNotFoundException;
import com.yumigo.mapper.NotificationMapper;
import com.yumigo.repository.NotificationRepository;
import com.yumigo.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final NotificationRepository notificationRepository;

    @Override
    public NotificationResponse createNotification(NotificationRequest request) {

        Notification notification = notificationMapper.toEntity(request);
        Notification savedNotification = notificationRepository.save(notification);
        return notificationMapper.toResponse(savedNotification);
    }

    @Override
    public List<NotificationResponse> getNotificationsByUserId(Long userId) {
        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(notificationMapper::toResponse)
                .toList();
    }

    @Override
    public List<NotificationResponse> getUnreadNotifications(Long userId) {
        return notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(notificationMapper::toResponse)
                .toList();
    }

    @Override
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId) {

        Notification notification = notificationRepository.findById(notificationId)
        .orElseThrow(()-> new NotificationNotFoundException("Notification Not Found With id : " + notificationId));

        notification.setIsRead(true);

        Notification updatedNotification = notificationRepository.save(notification);
        return notificationMapper.toResponse(updatedNotification);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {

    List<Notification> notifications = notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);

    notifications.forEach(notification -> notification.setIsRead(true));
    notificationRepository.saveAll(notifications);
    }

    @Override
    public void deleteNotification(Long notificationId) {
     Notification notification = notificationRepository.findById(notificationId)
             .orElseThrow(()-> new NotificationNotFoundException("Notification not found with id : "+notificationId));
     notificationRepository.delete(notification);
    }
}
