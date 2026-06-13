package com.ogidazepam.cart_service.models.dtos;

import lombok.Builder;

@Builder
public record CartItemResponse(Long id,
                               Double price,
                               Integer quantity,
                               Long productId,
                               String productName) {
}
