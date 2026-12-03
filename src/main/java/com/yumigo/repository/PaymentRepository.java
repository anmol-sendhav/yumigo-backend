package com.yumigo.repository;

import com.yumigo.entity.Payment;
import com.yumigo.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);

    Optional<Payment> findByGatewayPaymentId(String gatewayPaymentId);

    Optional<Payment> findByIdAndOrder_Customer_Id(Long id, Long customerId);

    List<Payment> findByOrder_IdOrderByCreatedAtDesc(Long orderId);

    Optional<Payment> findFirstByOrder_IdAndStatusOrderByAttemptNumberDesc(Long orderId,PaymentStatus status);

    boolean existsByGatewayPaymentId(String gatewayPaymentId);
}
