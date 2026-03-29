package com.ecommerce.app.repository;

import com.ecommerce.app.entity.Cart;
import com.ecommerce.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUser(User user);
}
