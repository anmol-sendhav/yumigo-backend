package com.yumigo.mapper;

import com.yumigo.config.RazorpayProperties;
import com.yumigo.dto.response.payment.CreatePaymentResponse;
import com.yumigo.dto.response.payment.PaymentResponse;
import com.yumigo.entity.Payment;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class PaymentMapper {

    private final RazorpayProperties razorpayProperties;

    public PaymentMapper(RazorpayProperties razorpayProperties) {
        this.razorpayProperties = razorpayProperties;
    }

    public CreatePaymentResponse toCreateResponse(Payment payment) {
        return new CreatePaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                razorpayProperties.keyId(),
                payment.getGatewayOrderId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getAttemptNumber()
        );
    }

    public PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getGatewayOrderId(),
                payment.getGatewayPaymentId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus(),
                payment.getAttemptNumber(),
                payment.getRefundedAmount() == null
                        ? BigDecimal.ZERO
                        : payment.getRefundedAmount(),
                payment.getCreatedAt()
        );
    }

    public PaymentResponse toPaymentResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getGatewayOrderId(),
                payment.getGatewayPaymentId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus(),
                payment.getAttemptNumber(),
                payment.getRefundedAmount(),
                payment.getCreatedAt()
        );
    }
}