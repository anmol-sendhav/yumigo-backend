package com.yumigo.dto.response.payment;

import com.yumigo.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long paymentId,
        Long orderId,
        String gatewayOrderId,
        String gatewayPaymentId,
        BigDecimal amount,
        String currency,
        PaymentStatus status,
        Integer attemptNumber,
        BigDecimal refundedAmount,
        LocalDateTime createdAt
) {
}
