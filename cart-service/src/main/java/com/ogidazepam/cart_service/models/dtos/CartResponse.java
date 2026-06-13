package com.ogidazepam.cart_service.models.dtos;

import lombok.Builder;

import java.util.List;

@Builder
public record CartResponse(Long id,
                           String customerName,
                           List<CartItemResponse> cartItems) {
}
