package com.ogidazepam.order_service.models.dtos;

import lombok.Builder;

@Builder
public record OrderItemResponse(Long id,
                                double unitPrice,
                                int quantity,
                                Long productId,
                                String productName) {
}
