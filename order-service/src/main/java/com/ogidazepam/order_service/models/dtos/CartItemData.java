package com.ogidazepam.order_service.models.dtos;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CartItemData(BigDecimal price,
                           Integer quantity,
                           Long productId,
                           String productName) {
}
