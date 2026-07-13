package com.ogidazepam.order_service.models.dtos;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record OrderItemResponse(Long id,
                                BigDecimal unitPrice,
                                int quantity,
                                Long productId,
                                String productName) {
}
