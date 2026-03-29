package com.ecommerce.service;

import com.ecommerce.dto.*;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.repository.OrderRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository orderRepository;
    @Mock CartService cartService;
    @Mock UserService userService;

    @InjectMocks OrderService orderService;

    private User user;
    private Cart cart;
    private Product product;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("test@example.com").build();
        product = Product.builder().id(1L).name("Laptop").price(new BigDecimal("999.99")).stockQuantity(5).build();
        cart = Cart.builder().id(1L).user(user).items(new ArrayList<>()).build();
    }

    @Test
    void createOrder_success() {
        CartItem cartItem = CartItem.builder().id(1L).cart(cart).product(product).quantity(2).build();
        cart.getItems().add(cartItem);

        OrderRequest request = new OrderRequest();
        request.setShippingAddress("123 Main St");

        Order savedOrder = Order.builder()
                .id(1L).user(user).status(OrderStatus.PENDING)
                .shippingAddress("123 Main St")
                .totalPrice(new BigDecimal("1999.98"))
                .items(new ArrayList<>())
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(cartService.getUserCart()).thenReturn(cart);
        when(orderRepository.save(any())).thenReturn(savedOrder);

        OrderResponse response = orderService.createOrder(request);

        assertThat(response.getStatus()).isEqualTo("PENDING");
        verify(cartService).clearCart(cart);
    }

    @Test
    void createOrder_emptyCart_throwsBadRequest() {
        OrderRequest request = new OrderRequest();
        request.setShippingAddress("123 Main St");

        when(userService.getCurrentUser()).thenReturn(user);
        when(cartService.getUserCart()).thenReturn(cart);

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Cart is empty");
    }

    @Test
    void getUserOrders_returnsOrderList() {
        Order order = Order.builder().id(1L).user(user).status(OrderStatus.PENDING)
                .totalPrice(BigDecimal.TEN).shippingAddress("123 St").items(new ArrayList<>()).build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(orderRepository.findByUserOrderByCreatedAtDesc(user)).thenReturn(List.of(order));

        List<OrderResponse> orders = orderService.getUserOrders();

        assertThat(orders).hasSize(1);
        assertThat(orders.get(0).getId()).isEqualTo(1L);
    }
}
