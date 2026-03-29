package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock OrderService orderService;

    @InjectMocks PaymentService paymentService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(paymentService, "stripeApiKey", "sk_test_dummy");
    }

    @Test
    void createPaymentIntent_nonPendingOrder_throwsBadRequest() {
        Order order = Order.builder()
                .id(1L)
                .status(OrderStatus.PAID)
                .totalPrice(new BigDecimal("100.00"))
                .build();

        when(orderService.findById(1L)).thenReturn(order);

        assertThatThrownBy(() -> paymentService.createPaymentIntent(1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("not in PENDING state");
    }

    @Test
    void handlePaymentSuccess_updatesStatusToPaid() {
        paymentService.handlePaymentSuccess(1L);
        verify(orderService).updateOrderStatus(1L, OrderStatus.PAID);
    }

    @Test
    void handlePaymentFailure_updatesStatusToFailed() {
        paymentService.handlePaymentFailure(1L);
        verify(orderService).updateOrderStatus(1L, OrderStatus.FAILED);
    }
}
