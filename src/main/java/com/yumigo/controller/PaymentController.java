package com.yumigo.controller;

import com.yumigo.dto.request.payment.RefundRequest;
import com.yumigo.dto.request.payment.VerifyPaymentRequest;
import com.yumigo.dto.response.payment.CreatePaymentResponse;
import com.yumigo.dto.response.payment.PaymentResponse;
import com.yumigo.security.CustomUserDetails;
import com.yumigo.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/orders/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CreatePaymentResponse> createPaymentOrder(@PathVariable Long orderId,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.createPaymentOrder(principal.getId(), orderId));
    }

    @PostMapping("/verify")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentResponse> verifyPayment(@Valid @RequestBody VerifyPaymentRequest request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(paymentService.verifyPayment(principal.getId(), request));
    }

    @GetMapping("/orders/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<PaymentResponse>> getOrderPayments(@PathVariable Long orderId,
    @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(paymentService.getOrderPayments(principal.getId(), orderId));
    }

    @GetMapping("/{paymentId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable Long paymentId,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(paymentService.getPayment(principal.getId(), paymentId));
    }

    @PostMapping("/{paymentId}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentResponse> refundPayment(@PathVariable Long paymentId,
         @Valid @RequestBody RefundRequest request) {
        return ResponseEntity.ok(paymentService.refundPayment(paymentId, request));
    }

    @PostMapping("/orders/{orderId}/collect-cod")
    @PreAuthorize("hasRole('DELIVERY_PARTNER')")
    public ResponseEntity<PaymentResponse> collectCodPayment(@PathVariable Long orderId,
          @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(paymentService.collectCodPayment(principal.getId(), orderId));
    }
}