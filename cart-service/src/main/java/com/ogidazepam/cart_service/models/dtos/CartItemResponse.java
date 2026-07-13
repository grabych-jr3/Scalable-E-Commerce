package com.ogidazepam.cart_service.models.dtos;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CartItemResponse(Long id,
                               BigDecimal price,
                               Integer quantity,
                               Long productId,
                               String productName) {
}
