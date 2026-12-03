package com.yumigo.dto.response.payment;

import java.math.BigDecimal;

public record CreatePaymentResponse(
        Long paymentId,
        Long orderId,
        String razorpayKeyId,
        String razorpayOrderId,
        BigDecimal amount,
        String currency,
        Integer attemptNumber
) {
}