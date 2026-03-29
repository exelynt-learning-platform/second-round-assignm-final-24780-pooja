package com.ecommerce.app.service;

import com.ecommerce.app.entity.*;
import com.ecommerce.app.exception.BadRequestException;
import com.ecommerce.app.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock OrderService orderService;
    @Mock OrderRepository orderRepository;
    @InjectMocks PaymentService paymentService;

    private User user;
    private Order order;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("john@test.com").role(Role.USER).build();
        order = Order.builder().id(1L).user(user).status(OrderStatus.PENDING)
                .totalPrice(BigDecimal.valueOf(999)).shippingAddress("123 Main St").build();
    }

    @Test
    void createPaymentIntent_wrongUser_throwsBadRequest() {
        when(orderService.findOrderById(1L)).thenReturn(order);

        assertThatThrownBy(() -> paymentService.createPaymentIntent(1L, "other@test.com"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Access denied");
    }

    @Test
    void createPaymentIntent_nonPendingOrder_throwsBadRequest() {
        order.setStatus(OrderStatus.PAID);
        when(orderService.findOrderById(1L)).thenReturn(order);

        assertThatThrownBy(() -> paymentService.createPaymentIntent(1L, "john@test.com"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("PENDING");
    }

    @Test
    void handlePaymentSuccess_updatesOrderToPaid() {
        when(orderRepository.findByStripePaymentIntentId("pi_123")).thenReturn(Optional.of(order));

        paymentService.handlePaymentSuccess("pi_123");

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        verify(orderRepository).save(order);
    }

    @Test
    void handlePaymentFailure_updatesOrderToFailed() {
        when(orderRepository.findByStripePaymentIntentId("pi_123")).thenReturn(Optional.of(order));

        paymentService.handlePaymentFailure("pi_123");

        assertThat(order.getStatus()).isEqualTo(OrderStatus.FAILED);
        verify(orderRepository).save(order);
    }
}
