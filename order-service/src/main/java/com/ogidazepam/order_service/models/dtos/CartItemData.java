package com.ogidazepam.order_service.models.dtos;

import lombok.Builder;

@Builder
public record CartItemData(Double price,
                           Integer quantity,
                           Long productId,
                           String productName) {
}
