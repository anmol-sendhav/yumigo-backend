package com.yumigo.service;

import com.yumigo.dto.request.payment.RefundRequest;
import com.yumigo.dto.request.payment.VerifyPaymentRequest;
import com.yumigo.dto.response.payment.CreatePaymentResponse;
import com.yumigo.dto.response.payment.PaymentResponse;
import java.util.List;

public interface PaymentService {

    CreatePaymentResponse createPaymentOrder(Long customerId, Long orderId);

    PaymentResponse verifyPayment(Long customerId, VerifyPaymentRequest request);

    List<PaymentResponse> getOrderPayments(Long customerId, Long orderId);

    PaymentResponse getPayment(Long customerId, Long paymentId);

    PaymentResponse refundPayment(Long paymentId, RefundRequest request);

    void handleWebhook(String payload, String signature, String eventId);

    PaymentResponse collectCodPayment(Long deliveryPartnerUserId, Long orderId);
}
