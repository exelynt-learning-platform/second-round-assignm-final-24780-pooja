package com.ecommerce.app.service;

import com.ecommerce.app.dto.OrderRequest;
import com.ecommerce.app.entity.*;
import com.ecommerce.app.exception.BadRequestException;
import com.ecommerce.app.repository.CartRepository;
import com.ecommerce.app.repository.OrderRepository;
import com.ecommerce.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository orderRepository;
    @Mock CartRepository cartRepository;
    @Mock UserRepository userRepository;
    @InjectMocks OrderService orderService;

    private User user;
    private Cart cart;
    private Product product;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("john@test.com").role(Role.USER).build();
        product = Product.builder().id(1L).name("Laptop").price(BigDecimal.valueOf(999)).stockQuantity(10).build();
        cart = Cart.builder().id(1L).user(user).items(new ArrayList<>()).build();
    }

    @Test
    void createOrder_emptyCart_throwsBadRequest() {
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

        OrderRequest request = new OrderRequest();
        request.setShippingAddress("123 Main St");

        assertThatThrownBy(() -> orderService.createOrder("john@test.com", request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void createOrder_success() {
        cart.getItems().add(CartItem.builder().id(1L).cart(cart).product(product).quantity(2).build());

        Order savedOrder = Order.builder()
                .id(1L).user(user).status(OrderStatus.PENDING)
                .shippingAddress("123 Main St")
                .totalPrice(BigDecimal.valueOf(1998))
                .orderItems(List.of(OrderItem.builder().product(product).quantity(2).price(BigDecimal.valueOf(999)).build()))
                .build();

        when(userRepository.findByEmail(any())).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(orderRepository.save(any())).thenReturn(savedOrder);
        when(cartRepository.save(any())).thenReturn(cart);

        OrderRequest request = new OrderRequest();
        request.setShippingAddress("123 Main St");

        var response = orderService.createOrder("john@test.com", request);

        assertThat(response.getStatus()).isEqualTo("PENDING");
        assertThat(response.getTotalPrice()).isEqualByComparingTo(BigDecimal.valueOf(1998));
    }

    @Test
    void getUserOrders_returnsOrders() {
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(user));
        when(orderRepository.findByUser(user)).thenReturn(List.of());

        var orders = orderService.getUserOrders("john@test.com");

        assertThat(orders).isEmpty();
    }
}
