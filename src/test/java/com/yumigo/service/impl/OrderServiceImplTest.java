package com.yumigo.service.impl;

import com.yumigo.dto.request.order.CancelOrderRequest;
import com.yumigo.dto.request.order.UpdateOrderStatusRequest;
import com.yumigo.entity.CustomerOrder;
import com.yumigo.entity.OrderStatusHistory;
import com.yumigo.entity.Restaurant;
import com.yumigo.entity.User;
import com.yumigo.enums.OrderStatus;
import com.yumigo.enums.PaymentStatus;
import com.yumigo.exception.BadRequestException;
import com.yumigo.exception.ResourceNotFoundException;
import com.yumigo.mapper.OrderMapper;
import com.yumigo.repository.CustomerOrderRepository;
import com.yumigo.repository.OrderStatusHistoryRepository;
import com.yumigo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock CustomerOrderRepository orderRepository;
    @Mock OrderStatusHistoryRepository historyRepository;
    @Mock UserRepository userRepository;
    @Mock OrderMapper orderMapper;
    @Mock ApplicationEventPublisher publisher;

    @InjectMocks OrderServiceImpl orderService;

    private CustomerOrder orderWith(OrderStatus status) {
        User owner = new User();      ReflectionTestUtils.setField(owner, "id", 10L);
        User customer = new User();   ReflectionTestUtils.setField(customer, "id", 20L);
        Restaurant restaurant = new Restaurant();
        restaurant.setOwner(owner);

        CustomerOrder order = new CustomerOrder();
        order.setStatus(status);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        return order;
    }

    @Test
    void owner_can_accept_a_placed_order() {
        CustomerOrder order = orderWith(OrderStatus.PLACED);
        when(orderRepository.findByIdAndRestaurantOwnerId(1L, 10L)).thenReturn(Optional.of(order));
        when(userRepository.getReferenceById(10L)).thenReturn(new User());

        orderService.updateStatus(10L, 1L, new UpdateOrderStatusRequest(OrderStatus.ACCEPTED, null));

        assertEquals(OrderStatus.ACCEPTED, order.getStatus());
        verify(historyRepository).save(any(OrderStatusHistory.class));
    }

    @Test
    void invalid_transition_is_rejected_and_nothing_is_saved() {
        CustomerOrder order = orderWith(OrderStatus.PLACED);
        when(orderRepository.findByIdAndRestaurantOwnerId(1L, 10L)).thenReturn(Optional.of(order));

        assertThrows(BadRequestException.class, () ->
                orderService.updateStatus(10L, 1L, new UpdateOrderStatusRequest(OrderStatus.DELIVERED, null)));

        assertEquals(OrderStatus.PLACED, order.getStatus());
        verify(historyRepository, never()).save(any());
    }

    @Test
    void delivered_sets_paid_and_delivered_time() {
        // Arrange
        CustomerOrder order = orderWith(OrderStatus.PICKED_UP);
        when(orderRepository.findByIdAndRestaurantOwnerId(1L, 10L)).thenReturn(Optional.of(order));
        when(userRepository.getReferenceById(10L)).thenReturn(new User());

        // Act
        orderService.updateStatus(10L, 1L, new UpdateOrderStatusRequest(OrderStatus.DELIVERED, null));

        // Assert
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        assertEquals(PaymentStatus.PAID, order.getPaymentStatus());
        assertNotNull(order.getDeliveredAt());
        verify(historyRepository).save(any(OrderStatusHistory.class));
    }

    @Test
    void customer_cannot_cancel_a_preparing_order() {
        // Arrange
        CustomerOrder order = orderWith(OrderStatus.PREPARING);
        when(orderRepository.findByIdAndCustomerId(1L, 10L)).thenReturn(Optional.of(order));

        // Act + Assert (the call must throw)
        assertThrows(BadRequestException.class,
                () -> orderService.cancel(10L, 1L,
                new CancelOrderRequest("Changed my mind")));

        // the order is untouched and nothing was written
        assertEquals(OrderStatus.PREPARING, order.getStatus());
        verify(historyRepository, never()).save(any());
    }

    @Test
    void order_of_another_owner_returns_not_found() {
        // Arrange: the repository finds nothing for this owner
        when(orderRepository.findByIdAndRestaurantOwnerId(1L, 99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class,
        () -> orderService.updateStatus(99L, 1L,
        new UpdateOrderStatusRequest(OrderStatus.ACCEPTED, null)));

        verifyNoInteractions(historyRepository);
    }
}
