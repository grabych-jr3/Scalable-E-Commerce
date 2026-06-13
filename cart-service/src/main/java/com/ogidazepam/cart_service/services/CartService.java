package com.ogidazepam.cart_service.services;

import com.ogidazepam.cart_service.models.dtos.CartItemChangeQuantityRequest;
import com.ogidazepam.cart_service.models.dtos.CartItemRequest;
import com.ogidazepam.cart_service.models.dtos.CartItemResponse;
import com.ogidazepam.cart_service.models.dtos.CartResponse;

import java.util.List;

public interface CartService {
    void createCart(String username);
    void addToCart(CartItemRequest dto, String subject);
    CartResponse getCart(String subject);
    void changeQuantity(CartItemChangeQuantityRequest dto, String subject);
    void clearCart(String subject);

    // Internal
    List<CartItemResponse> getCartItems(String subject);
}
