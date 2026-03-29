package com.ecommerce.app.service;

import com.ecommerce.app.dto.CartItemRequest;
import com.ecommerce.app.entity.*;
import com.ecommerce.app.repository.CartRepository;
import com.ecommerce.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock CartRepository cartRepository;
    @Mock UserRepository userRepository;
    @Mock ProductService productService;
    @InjectMocks CartService cartService;

    private User user;
    private Product product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).email("john@test.com").role(Role.USER).build();
        product = Product.builder().id(1L).name("Laptop").price(BigDecimal.valueOf(999)).stockQuantity(10).build();
        cart = Cart.builder().id(1L).user(user).items(new ArrayList<>()).build();
    }

    @Test
    void addItem_newItem_addsToCart() {
        CartItemRequest request = new CartItemRequest();
        request.setProductId(1L); request.setQuantity(2);

        when(userRepository.findByEmail(any())).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(productService.findById(1L)).thenReturn(product);
        when(cartRepository.save(any())).thenReturn(cart);

        var response = cartService.addItem("john@test.com", request);

        assertThat(response).isNotNull();
        verify(cartRepository).save(cart);
    }

    @Test
    void getCart_returnsCartResponse() {
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any())).thenReturn(cart);

        var response = cartService.getCart("john@test.com");

        assertThat(response.getCartId()).isEqualTo(1L);
        assertThat(response.getItems()).isEmpty();
    }

    @Test
    void removeItem_notFound_throwsException() {
        cart.getItems().add(CartItem.builder().id(1L).cart(cart).product(product).quantity(1).build());

        when(userRepository.findByEmail(any())).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

        assertThatThrownBy(() -> cartService.removeItem("john@test.com", 99L))
                .hasMessageContaining("Cart item not found");
    }
}
