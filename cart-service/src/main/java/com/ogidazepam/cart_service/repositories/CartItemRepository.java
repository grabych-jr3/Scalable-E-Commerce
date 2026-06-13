package com.ogidazepam.cart_service.repositories;

import com.ogidazepam.cart_service.models.entities.Cart;
import com.ogidazepam.cart_service.models.entities.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByIdAndCartCustomerName(Long cartItemId, String customerName);
    Optional<CartItem> findByCartIdAndProductId(Long cartId, Long productId);
}
