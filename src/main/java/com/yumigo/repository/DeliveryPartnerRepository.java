package com.yumigo.repository;

import com.yumigo.entity.DeliveryPartner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner, Long> {

    Optional<DeliveryPartner> findByUser_Id(Long userId);

    Optional<DeliveryPartner> findByIdAndAvailableTrue(Long id);
}
