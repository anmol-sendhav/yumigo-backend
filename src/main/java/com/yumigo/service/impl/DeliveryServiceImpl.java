package com.yumigo.service.impl;

import com.yumigo.dto.request.delivery.AssignDeliveryRequest;
import com.yumigo.dto.request.event.OrderStatusChangedEvent;
import com.yumigo.dto.response.delivery.DeliveryResponse;
import com.yumigo.entity.*;
import com.yumigo.enums.OrderStatus;
import com.yumigo.enums.PaymentStatus;
import com.yumigo.enums.Role;
import com.yumigo.enums.UserStatus;
import com.yumigo.exception.BadRequestException;
import com.yumigo.exception.ResourceNotFoundException;
import com.yumigo.repository.*;
import com.yumigo.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final CustomerOrderRepository orderRepository;
    private final DeliveryPartnerRepository partnerRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher publisher;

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

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryResponse> getMyDeliveries(Long userId) {

        DeliveryPartner partner = partnerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery Partner", userId));

        return deliveryRepository
                .findAllByPartner_IdOrderByAssignedAtDesc(partner.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeliveryResponse pickupDelivery(Long deliveryId, Long userId) {

        DeliveryPartner partner = partnerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery Partner", userId));

        Delivery delivery = deliveryRepository.findByIdAndPartner_Id(deliveryId, partner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery", deliveryId));

        CustomerOrder order = delivery.getOrder();

        if (delivery.getPickedUpAt() != null) {
            throw new BadRequestException("This delivery has already been picked up");
        }

        if (delivery.getDeliveredAt() != null) {
            throw new BadRequestException("This delivery is already completed");
        }

        if (order.getStatus() != OrderStatus.READY) {
            throw new BadRequestException("Food can only be picked up when the order is READY");
        }

        delivery.setPickedUpAt(LocalDateTime.now());

        updateOrderStatus(
                order,
                OrderStatus.PICKED_UP,
                partner.getUser(),
                "Delivery partner picked up the order"
        );
        return toResponse(delivery);
    }

    @Override
    @Transactional
    public DeliveryResponse completeDelivery(Long deliveryId, Long userId) {

        DeliveryPartner partner = partnerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery Partner", userId));

        Delivery delivery = deliveryRepository.findByIdAndPartner_Id(deliveryId, partner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery", deliveryId));

        CustomerOrder order = delivery.getOrder();

        if (delivery.getPickedUpAt() == null) {
            throw new BadRequestException("You must pick up the order before completing delivery");
        }

        if (delivery.getDeliveredAt() != null) {
            throw new BadRequestException("This delivery is already completed");
        }

        if (order.getStatus() != OrderStatus.PICKED_UP) {
            throw new BadRequestException("Order must be PICKED_UP before completing delivery");
        }

        delivery.setDeliveredAt(LocalDateTime.now());

        updateOrderStatus(
                order,
                OrderStatus.DELIVERED,
                partner.getUser(),
                "Order successfully delivered to customer"
        );

        // Partner is available for the next delivery.
        partner.setAvailable(true);
        return toResponse(delivery);
    }

    private void updateOrderStatus(CustomerOrder order, OrderStatus target, User actor, String remark) {

        OrderStatus previousStatus = order.getStatus();
        order.setStatus(target);

        if (target == OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
            order.setPaymentStatus(PaymentStatus.PAID);
        }

        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setFromStatus(previousStatus);
        history.setToStatus(target);
        history.setChangedBy(actor);
        history.setRemark(remark);

        historyRepository.save(history);

        publisher.publishEvent(new OrderStatusChangedEvent(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomer().getId(),
                order.getRestaurant().getOwner().getId(),
                previousStatus,
                target));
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