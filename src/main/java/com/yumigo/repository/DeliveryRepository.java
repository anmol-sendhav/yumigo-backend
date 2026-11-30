package com.yumigo.repository;

import com.yumigo.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    Optional<Delivery> findByIdAndPartner_Id(Long deliveryId, Long partnerId);
}
