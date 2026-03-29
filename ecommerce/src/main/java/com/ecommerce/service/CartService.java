package com.ecommerce.service;

import com.ecommerce.dto.*;
import com.ecommerce.entity.*;
import com.ecommerce.exception.*;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductService productService;
    private final UserService userService;

    public CartResponse getCart() {
        return toResponse(getUserCart());
    }

    @Transactional
    public CartResponse addItem(CartItemRequest request) {
        Cart cart = getUserCart();
        Product product = productService.findById(request.getProductId());

        if (product.getStockQuantity() < request.getQuantity()) {
            throw new BadRequestException("Insufficient stock for product: " + product.getName());
        }

        cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(request.getProductId()))
                .findFirst()
                .ifPresentOrElse(
                        item -> item.setQuantity(item.getQuantity() + request.getQuantity()),
                        () -> cart.getItems().add(CartItem.builder()
                                .cart(cart).product(product).quantity(request.getQuantity()).build())
                );

        return toResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse updateItem(Long itemId, CartItemRequest request) {
        Cart cart = getUserCart();
        CartItem item = findCartItem(cart, itemId);

        if (request.getQuantity() == 0) {
            cart.getItems().remove(item);
        } else {
            if (item.getProduct().getStockQuantity() < request.getQuantity()) {
                throw new BadRequestException("Insufficient stock");
            }
            item.setQuantity(request.getQuantity());
        }

        return toResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse removeItem(Long itemId) {
        Cart cart = getUserCart();
        cart.getItems().remove(findCartItem(cart, itemId));
        return toResponse(cartRepository.save(cart));
    }

    @Transactional
    public void clearCart(Cart cart) {
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    public Cart getUserCart() {
        User user = userService.getCurrentUser();
        return cartRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
    }

    private CartItem findCartItem(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + itemId));
    }

    private CartResponse toResponse(Cart cart) {
        CartResponse response = new CartResponse();
        response.setId(cart.getId());

        List<CartResponse.CartItemResponse> items = cart.getItems().stream().map(item -> {
            CartResponse.CartItemResponse r = new CartResponse.CartItemResponse();
            r.setId(item.getId());
            r.setProductId(item.getProduct().getId());
            r.setProductName(item.getProduct().getName());
            r.setProductPrice(item.getProduct().getPrice());
            r.setQuantity(item.getQuantity());
            r.setSubtotal(item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            return r;
        }).toList();

        response.setItems(items);
        response.setTotalPrice(items.stream()
                .map(CartResponse.CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return response;
    }
}
