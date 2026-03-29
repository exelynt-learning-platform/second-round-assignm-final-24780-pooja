package com.ecommerce.app.service;

import com.ecommerce.app.dto.CartItemRequest;
import com.ecommerce.app.dto.CartItemResponse;
import com.ecommerce.app.dto.CartResponse;
import com.ecommerce.app.entity.*;
import com.ecommerce.app.exception.BadRequestException;
import com.ecommerce.app.exception.ResourceNotFoundException;
import com.ecommerce.app.repository.CartRepository;
import com.ecommerce.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductService productService;

    @Transactional
    public CartResponse addItem(String email, CartItemRequest request) {
        Cart cart = getOrCreateCart(email);
        Product product = productService.findById(request.getProductId());

        cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(product.getId()))
                .findFirst()
                .ifPresentOrElse(
                        item -> item.setQuantity(item.getQuantity() + request.getQuantity()),
                        () -> cart.getItems().add(CartItem.builder()
                                .cart(cart).product(product).quantity(request.getQuantity()).build())
                );
        return toResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse updateItem(String email, Long cartItemId, Integer quantity) {
        Cart cart = getCartByEmail(email);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + cartItemId));

        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            item.setQuantity(quantity);
        }
        return toResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse removeItem(String email, Long cartItemId) {
        Cart cart = getCartByEmail(email);
        boolean removed = cart.getItems().removeIf(i -> i.getId().equals(cartItemId));
        if (!removed) throw new ResourceNotFoundException("Cart item not found: " + cartItemId);
        return toResponse(cartRepository.save(cart));
    }

    public CartResponse getCart(String email) {
        return toResponse(getOrCreateCart(email));
    }

    public Cart getOrCreateCart(String email) {
        User user = getUser(email);
        return cartRepository.findByUser(user)
                .orElseGet(() -> cartRepository.save(Cart.builder().user(user).build()));
    }

    private Cart getCartByEmail(String email) {
        User user = getUser(email);
        return cartRepository.findByUser(user)
                .orElseThrow(() -> new BadRequestException("Cart not found"));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream().map(item -> {
            CartItemResponse r = new CartItemResponse();
            r.setCartItemId(item.getId());
            r.setProductId(item.getProduct().getId());
            r.setProductName(item.getProduct().getName());
            r.setPrice(item.getProduct().getPrice());
            r.setQuantity(item.getQuantity());
            return r;
        }).toList();

        CartResponse response = new CartResponse();
        response.setCartId(cart.getId());
        response.setItems(items);
        return response;
    }
}
