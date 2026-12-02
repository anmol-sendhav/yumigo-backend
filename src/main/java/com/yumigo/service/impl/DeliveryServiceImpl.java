package com.yumigo.service.impl;

import com.yumigo.dto.request.delivery.AssignDeliveryRequest;
import com.yumigo.dto.response.delivery.DeliveryResponse;
import com.yumigo.entity.CustomerOrder;
import com.yumigo.entity.Delivery;
import com.yumigo.entity.DeliveryPartner;
import com.yumigo.enums.OrderStatus;
import com.yumigo.enums.Role;
import com.yumigo.enums.UserStatus;
import com.yumigo.exception.BadRequestException;
import com.yumigo.exception.ResourceNotFoundException;
import com.yumigo.repository.CustomerOrderRepository;
import com.yumigo.repository.DeliveryPartnerRepository;
import com.yumigo.repository.DeliveryRepository;
import com.yumigo.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final CustomerOrderRepository orderRepository;
    private final DeliveryPartnerRepository partnerRepository;

    @Override
    @Transactional
    public DeliveryResponse assignDelivery(Long orderId, AssignDeliveryRequest request) {

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        if (order.getStatus() != OrderStatus.READY) {
            throw new BadRequestException("Delivery can only be assigned to READY orders");
        }

        if (deliveryRepository.existsByOrder_Id(orderId)) {
            throw new BadRequestException("Delivery is already assigned to this order");
        }

        DeliveryPartner partner = partnerRepository.findByIdAndAvailableTrue(request.deliveryPartnerId())
        .orElseThrow(() -> new ResourceNotFoundException("Available Delivery Partner", request.deliveryPartnerId()));

        if (partner.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new BadRequestException("Delivery partner account is not active");
        }

        if (partner.getUser().getRole() != Role.DELIVERY_PARTNER) {
            throw new BadRequestException(
                    "Selected user is not a delivery partner");
        }

        Delivery delivery = new Delivery();
        delivery.setOrder(order);
        delivery.setPartner(partner);
        delivery.setAssignedAt(LocalDateTime.now());

        partner.setAvailable(false);

        Delivery saved = deliveryRepository.save(delivery);
        return toResponse(saved);
    }

    private DeliveryResponse toResponse(Delivery delivery) {

        return new DeliveryResponse(
                delivery.getId(),
                delivery.getOrder().getId(),
                delivery.getOrder().getOrderNumber(),
                delivery.getPartner().getId(),
                delivery.getPartner().getUser().getId(),
                delivery.getPartner().getUser().getName(),
                delivery.getAssignedAt(),
                delivery.getPickedUpAt(),
                delivery.getDeliveredAt()
        );
    }
}