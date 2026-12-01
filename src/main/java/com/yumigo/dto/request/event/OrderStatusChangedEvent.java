package com.yumigo.dto.request.event;

import com.yumigo.enums.OrderStatus;

public record OrderStatusChangedEvent(Long orderId, String orderNumber, Long customerId,
                                      Long ownerId, OrderStatus from, OrderStatus to) {}
