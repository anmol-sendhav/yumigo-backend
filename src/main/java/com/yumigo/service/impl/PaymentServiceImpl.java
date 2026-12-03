package com.yumigo.service.impl;

import com.yumigo.config.RazorpayProperties;
import com.yumigo.dto.payment.PaymentEntity;
import com.yumigo.dto.request.event.OrderStatusChangedEvent;
import com.yumigo.dto.request.payment.RefundRequest;
import com.yumigo.dto.request.payment.VerifyPaymentRequest;
import com.yumigo.dto.response.payment.CreatePaymentResponse;
import com.yumigo.dto.response.payment.PaymentResponse;
import com.yumigo.entity.*;
import com.yumigo.enums.OrderStatus;
import com.yumigo.enums.PaymentMethod;
import com.yumigo.enums.PaymentStatus;
import com.yumigo.exception.BadRequestException;
import com.yumigo.exception.ResourceNotFoundException;
import com.yumigo.mapper.PaymentMapper;
import com.yumigo.repository.*;
import com.yumigo.service.PaymentService;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final RazorpayClient razorpayClient;
    private final RazorpayProperties razorpayProperties;
    private final PaymentRepository paymentRepository;
    private final CustomerOrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final PaymentWebhookEventRepository webhookRepository;
    private final PaymentRefundRepository refundRepository;
    private final DeliveryRepository deliveryRepository;
    private final ApplicationEventPublisher publisher;
    private final PaymentMapper paymentMapper;
    private final PaymentEntity paymentEntity;

    @Override
    @Transactional
    public CreatePaymentResponse createPaymentOrder(Long customerId, Long orderId) {
        CustomerOrder order = getCustomerOrder(customerId, orderId);

        if (order.getPaymentMethod() != PaymentMethod.ONLINE) {
            throw new BadRequestException("This order is not an online payment order");
        }

        if (order.getStatus() != OrderStatus.PAYMENT_PENDING || order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BadRequestException("This order is not awaiting payment");
        }

        var existing = paymentRepository
                .findFirstByOrder_IdAndStatusOrderByAttemptNumberDesc(orderId, PaymentStatus.PENDING);

        if (existing.isPresent()) {
            Payment payment = existing.get();
            return paymentMapper.toCreateResponse(payment);
        }

        int attempt = paymentRepository.findByOrder_IdOrderByCreatedAtDesc(orderId)
                .stream()
                .mapToInt(p -> p.getAttemptNumber() == null ? 0 : p.getAttemptNumber())
                .max()
                .orElse(0) + 1;

        try {
            long amountInPaise = order.getTotalAmount()
                    .movePointRight(2)
                    .longValueExact();

            if (amountInPaise <= 0) {
                throw new BadRequestException("Payment amount must be greater than zero");
            }

            JSONObject request = new JSONObject();
            request.put("amount", amountInPaise);
            request.put("currency", "INR");
            request.put("receipt", order.getOrderNumber());
            request.put("notes", new JSONObject()
                    .put("yumigo_order_id", order.getId().toString()));

            com.razorpay.Order gatewayOrder = razorpayClient.orders.create(request);

            Payment payment = new Payment();
            payment.setOrder(order);
            payment.setProvider("RAZORPAY");
            payment.setGatewayOrderId(gatewayOrder.get("id"));
            payment.setAmount(order.getTotalAmount());
            payment.setCurrency("INR");
            payment.setStatus(PaymentStatus.PENDING);
            payment.setAttemptNumber(attempt);
            payment.setRefundedAmount(BigDecimal.ZERO);
            return paymentMapper.toCreateResponse(paymentRepository.save(payment));

        } catch (RazorpayException ex) {
            throw new BadRequestException("Unable to create payment order with Razorpay");
        }
    }


    @Override
    @Transactional
    public PaymentResponse verifyPayment(Long customerId, VerifyPaymentRequest request) {

        Payment payment = paymentRepository
                .findByGatewayOrderId(request.razorpayOrderId())
                .orElseThrow(() -> new BadRequestException("Invalid payment order"));

        CustomerOrder order = payment.getOrder();

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new BadRequestException("You cannot verify another customer's payment");
        }

        if (payment.getStatus() == PaymentStatus.PAID) {
            return paymentMapper.toResponse(payment);
        }

        if (order.getStatus() != OrderStatus.PAYMENT_PENDING) {
            throw new BadRequestException("Order is not awaiting payment");
        }

        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", request.razorpayOrderId());
            options.put("razorpay_payment_id", request.razorpayPaymentId());
            options.put("razorpay_signature", request.razorpaySignature());

            boolean valid = Utils.verifyPaymentSignature(options, razorpayProperties.keySecret());

            if (!valid) {
                throw new BadRequestException("Payment signature verification failed");
            }

            com.razorpay.Payment gatewayPayment = razorpayClient.payments.fetch(request.razorpayPaymentId());

            String gatewayOrderId = gatewayPayment.get("order_id");
            String gatewayStatus = gatewayPayment.get("status");
            String gatewayCurrency = gatewayPayment.get("currency");

            Number amountValue = gatewayPayment.get("amount");
            if (amountValue == null) {
                throw new BadRequestException("Payment amount is missing");
            }

            long gatewayAmount = amountValue.longValue();
            long expectedAmount = payment.getAmount().movePointRight(2).longValueExact();

            if (!request.razorpayOrderId().equals(gatewayOrderId)) {
                throw new BadRequestException("Razorpay order ID mismatch");
            }

            if (gatewayAmount != expectedAmount) {
                throw new BadRequestException("Payment amount mismatch");
            }

            if (!"INR".equalsIgnoreCase(gatewayCurrency)) {
                throw new BadRequestException("Invalid payment currency");
            }

            if (!"captured".equalsIgnoreCase(gatewayStatus)) {
                throw new BadRequestException("Payment has not been captured");
            }

            markPaymentPaid(payment, request.razorpayPaymentId());
            return paymentMapper.toResponse(payment);

        } catch (RazorpayException ex) {
            throw new BadRequestException("Unable to verify payment with Razorpay");
        }
    }

    private void markPaymentPaid(Payment payment, String gatewayPaymentId) {
        if (payment.getStatus() == PaymentStatus.PAID) {
            return;
        }

        paymentRepository.findByGatewayPaymentId(gatewayPaymentId)
                .filter(existing -> !existing.getId().equals(payment.getId()))
                .ifPresent(existing -> {
                    throw new BadRequestException("This gateway payment is already linked");
                });

        CustomerOrder order = payment.getOrder();

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BadRequestException("This order has already been paid");
        }

        OrderStatus previousStatus = order.getStatus();

        payment.setGatewayPaymentId(gatewayPaymentId);
        payment.setStatus(PaymentStatus.PAID);
        payment.setFailureReason(null);
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setStatus(OrderStatus.PLACED);

        User customer = order.getCustomer();

        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setFromStatus(previousStatus);
        history.setToStatus(OrderStatus.PLACED);
        history.setChangedBy(customer);
        history.setRemark("Online payment verified and captured");
        historyRepository.save(history);

        paymentRepository.save(payment);
        orderRepository.save(order);

        publisher.publishEvent(new OrderStatusChangedEvent(
                order.getId(),
                order.getOrderNumber(),
                customer.getId(),
                order.getRestaurant().getOwner().getId(),
                previousStatus,
                OrderStatus.PLACED));
    }

    @Override
    @Transactional
    public List<PaymentResponse> getOrderPayments(Long customerId, Long orderId) {
        getCustomerOrder(customerId, orderId);

        return paymentRepository.findByOrder_IdOrderByCreatedAtDesc(orderId)
                .stream()
                .map(paymentMapper::toPaymentResponse)
                .toList();
    }

    @Override
    @Transactional
    public PaymentResponse getPayment(Long customerId, Long paymentId) {
        Payment payment = paymentRepository.findByIdAndOrder_Customer_Id(paymentId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));
        return paymentMapper.toPaymentResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse refundPayment(Long paymentId, RefundRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));

        if (payment.getStatus() != PaymentStatus.PAID  && payment.getStatus() != PaymentStatus.PARTIALLY_REFUNDED) {
            throw new BadRequestException("Only paid or partially refunded payments can be refunded");
        }

        BigDecimal alreadyRefunded = payment.getRefundedAmount() == null ?
                BigDecimal.ZERO : payment.getRefundedAmount();

        BigDecimal remaining = payment.getAmount().subtract(alreadyRefunded);

        if (request.amount().compareTo(remaining) > 0) {
            throw new BadRequestException("Refund amount exceeds the remaining refundable amount");
        }

        try {
            JSONObject refundRequest = new JSONObject();
            refundRequest.put("amount", request.amount().movePointRight(2).longValueExact());

            if (request.reason() != null && !request.reason().isBlank()) {
                refundRequest.put("notes", new JSONObject().put("reason", request.reason()));
            }

            com.razorpay.Refund gatewayRefund =
                    razorpayClient.payments.refund(payment.getGatewayPaymentId(), refundRequest);

            String refundId = gatewayRefund.get("id");
            String refundStatus = gatewayRefund.get("status");

            PaymentRefund refund = new PaymentRefund();
            refund.setPayment(payment);
            refund.setGatewayRefundId(refundId);
            refund.setAmount(request.amount());
            refund.setStatus(refundStatus);
            refund.setReason(request.reason());
            refundRepository.save(refund);

            if ("processed".equalsIgnoreCase(refundStatus)) {
                BigDecimal totalRefunded = alreadyRefunded.add(request.amount());
                payment.setRefundedAmount(totalRefunded);

                payment.setStatus(totalRefunded.compareTo(payment.getAmount()) == 0
                        ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED);

                paymentRepository.save(payment);
            } else {
                payment.setStatus(PaymentStatus.REFUND_PENDING);
                paymentRepository.save(payment);
            }
            return paymentMapper.toPaymentResponse(payment);

        } catch (RazorpayException ex) {
            throw new BadRequestException("Unable to initiate refund with Razorpay");
        }
    }

    @Override
    @Transactional
    public void handleWebhook(String payload, String signature, String eventId) {
        if (eventId == null || eventId.isBlank()) {
            throw new BadRequestException("Missing Razorpay event ID");
        }

        if (!verifyWebhookSignature(payload, signature)) {
            throw new BadRequestException("Invalid Razorpay webhook signature");
        }

        if (webhookRepository.existsByEventId(eventId)) {
            return;
        }

        JSONObject root = new JSONObject(payload);
        String eventType = root.optString("event");

        PaymentWebhookEvent webhookEvent = new PaymentWebhookEvent();
        webhookEvent.setEventId(eventId);
        webhookEvent.setEventType(eventType);
        webhookEvent.setProcessed(false);
        webhookRepository.save(webhookEvent);

        JSONObject payloadObject = root.optJSONObject("payload");

        if (payloadObject == null) {
            throw new BadRequestException("Invalid webhook payload");
        }

        JSONObject paymentObject = payloadObject.optJSONObject("payment");

        if (paymentObject == null) {
            throw new BadRequestException("Invalid payment webhook payload");
        }

        JSONObject paymentEntity = paymentObject.optJSONObject("entity");

        if (paymentEntity == null) {
            throw new BadRequestException("Payment entity missing in webhook");
        }

        if (paymentEntity != null) {
            String gatewayPaymentId = paymentEntity.optString("id");
            String gatewayOrderId = paymentEntity.optString("order_id");

            Payment payment = paymentRepository.findByGatewayOrderId(gatewayOrderId).orElse(null);

            if (payment != null) {
                if ("payment.captured".equals(eventType)) {
                    markPaymentPaid(payment, gatewayPaymentId);
                } else if ("payment.failed".equals(eventType)
                        && payment.getStatus() == PaymentStatus.PENDING) {
                    payment.setStatus(PaymentStatus.FAILED);
                    payment.setFailureReason(
                            paymentEntity.optString("error_description", "Payment failed"));
                    paymentRepository.save(payment);
                }
            }
        }
        webhookEvent.setProcessed(true);
        webhookEvent.setProcessedAt(LocalDateTime.now());
        webhookRepository.save(webhookEvent);
    }

    private boolean verifyWebhookSignature(String payload, String signature) {
        try {
            if (signature == null || signature.isBlank()) {
                return false;
            }

            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(
                razorpayProperties.webhookSecret().getBytes(StandardCharsets.UTF_8),"HmacSHA256"));

            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String expected = HexFormat.of().formatHex(digest);

            return MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8), signature.getBytes(StandardCharsets.UTF_8));

        } catch (Exception ex) {
            throw new BadRequestException("Could not validate webhook signature");
        }
    }

    @Override
    @Transactional
    public PaymentResponse collectCodPayment(Long deliveryPartnerUserId, Long orderId) {

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        if (order.getPaymentMethod() != PaymentMethod.COD) {
            throw new BadRequestException("This order is not a cash-on-delivery order");
        }

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new BadRequestException("COD can be collected only after delivery");
        }

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BadRequestException("This COD order is already paid");
        }

        boolean assignedToPartner =deliveryRepository.existsByOrder_IdAndPartner_User_Id(orderId, deliveryPartnerUserId);

        if (!assignedToPartner) {
            throw new BadRequestException("This order is not assigned to you");
        }

        order.setPaymentStatus(PaymentStatus.PAID);
        orderRepository.save(order);

        return new PaymentResponse(
                null,
                order.getId(),
                null,
                null,
                order.getTotalAmount(),
                "INR",
                PaymentStatus.PAID,
                null,
                BigDecimal.ZERO,
                LocalDateTime.now()
        );
    }

    private CustomerOrder getCustomerOrder(Long customerId, Long orderId) {
        return orderRepository.findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
    }
}