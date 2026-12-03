package com.yumigo.repository;

import com.yumigo.entity.Delivery;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    Optional<Delivery> findByIdAndPartner_Id(Long deliveryId, Long partnerId);

    Optional<Delivery> findByOrder_Id(Long orderId);

    boolean existsByOrder_Id(Long orderId);

    boolean existsByIdAndOrder_Customer_Id(Long deliveryId, Long customerId);

    boolean existsByIdAndPartner_User_Id(Long deliveryId, Long userId);

    @EntityGraph(attributePaths = {
            "order",
            "order.restaurant",
            "order.restaurant.owner",
            "order.customer",
            "partner",
            "partner.user"
    })
    List<Delivery> findAllByPartner_IdOrderByAssignedAtDesc(Long partnerId);

    boolean existsByOrder_IdAndPartner_User_Id(Long orderId, Long userId);

}