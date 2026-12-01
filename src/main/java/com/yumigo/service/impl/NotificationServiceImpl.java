package com.yumigo.service.impl;

import com.yumigo.dto.common.PageResponse;
import com.yumigo.dto.response.notification.NotificationResponse;
import com.yumigo.dto.response.notification.UnreadCountResponse;
import com.yumigo.entity.Notification;
import com.yumigo.enums.NotificationType;
import com.yumigo.exception.NotificationNotFoundException;
import com.yumigo.mapper.NotificationMapper;
import com.yumigo.repository.NotificationRepository;
import com.yumigo.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

private final NotificationRepository notificationRepository;
private final NotificationMapper notificationMapper;
private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void notifyUser(
            Long userId,
            Long orderId,
            NotificationType type,
            String title,
            String message) {

        Notification n = new Notification();
        n.setUserId(userId);
        n.setOrderId(orderId);
        n.setNotificationType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setIsRead(false);

        Notification saved = notificationRepository.save(n);
        NotificationResponse response = notificationMapper.toResponse(saved);
        messagingTemplate.convertAndSendToUser(String.valueOf(userId),
                "/queue/notifications", response);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getMyNotifications(Long userId, boolean unreadOnly,
                                                                 int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by("createdAt").descending());
        Page<Notification> result = unreadOnly
                ? notificationRepository.findByUserIdAndIsReadFalse(userId, pageable)
                : notificationRepository.findByUserId(userId, pageable);
        return PageResponse.from(result.map(notificationMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public UnreadCountResponse getUnreadCount(Long userId) {
        return new UnreadCountResponse(notificationRepository.countByUserIdAndIsReadFalse(userId));
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long userId, Long notificationId) {
        Notification n = findOwned(userId, notificationId);
        n.setIsRead(true);
        return notificationMapper.toResponse(n);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long notificationId) {
        notificationRepository.delete(findOwned(userId, notificationId));
    }

    private Notification findOwned(Long userId, Long notificationId) {
        return notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new NotificationNotFoundException(
                        "Notification not found with id : " + notificationId));
    }
}
