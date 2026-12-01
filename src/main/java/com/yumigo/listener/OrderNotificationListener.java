package com.yumigo.listener;

import com.yumigo.dto.request.event.OrderStatusChangedEvent;
import com.yumigo.enums.NotificationType;
import com.yumigo.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderNotificationListener {

    private final NotificationService notificationService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderStatusChanged(OrderStatusChangedEvent e) {
        try {
            String no = e.orderNumber();
            switch (e.to()) {
                case PLACED -> {
                    sendSafely(e.customerId(), e, NotificationType.ORDER, "Order placed",
                            "Your order " + no + " has been placed.");
                    sendSafely(e.ownerId(), e, NotificationType.ORDER, "New order received",
                            "Order " + no + " is waiting for your response.");
                }
                case ACCEPTED  -> sendSafely(e.customerId(), e, NotificationType.ORDER, "Order accepted",
                        "The restaurant accepted order " + no + ".");
                case REJECTED  -> sendSafely(e.customerId(), e, NotificationType.ORDER, "Order rejected",
                        "The restaurant could not accept order " + no + ".");
                case PREPARING -> sendSafely(e.customerId(), e, NotificationType.ORDER, "Preparing your food",
                        "Order " + no + " is being prepared.");
                case READY     -> sendSafely(e.customerId(), e, NotificationType.ORDER, "Order ready",
                        "Order " + no + " is ready for pickup.");
                case PICKED_UP -> sendSafely(e.customerId(), e, NotificationType.DELIVERY, "On the way",
                        "Order " + no + " has been picked up.");
                case DELIVERED -> sendSafely(e.customerId(), e, NotificationType.DELIVERY, "Delivered",
                        "Order " + no + " was delivered. Enjoy your meal!");
                case CANCELLED -> sendSafely(e.ownerId(), e, NotificationType.ORDER, "Order cancelled",
                        "The customer cancelled order " + no + ".");
                default -> { }
            }
        } catch (Exception ex) {
            log.warn("Could not create notification for order {}", e.orderId(), ex);
        }
    }

    private void sendSafely(
            Long userId,
            OrderStatusChangedEvent e,
            NotificationType type,
            String title,
            String message) {

        try {
            notificationService.notifyUser(userId, e.orderId(), type, title, message);
        } catch (Exception ex) {
            log.warn("Could not notify user {} for order {}", userId, e.orderId(), ex);
        }
    }
}
