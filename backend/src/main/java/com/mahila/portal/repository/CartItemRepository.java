package com.mahila.portal.repository;

import com.mahila.portal.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartIdAndProductId(Long cartId, Long productId);
    Optional<CartItem> findByIdAndCartUserId(Long id, Long userId);
    void deleteByCartId(Long cartId);
}
