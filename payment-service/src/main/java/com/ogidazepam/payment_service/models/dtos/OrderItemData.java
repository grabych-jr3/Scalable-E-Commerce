package com.ogidazepam.payment_service.models.dtos;

import lombok.Builder;

@Builder
public record OrderItemData(int quantity,
                            double unitPrice,
                            Long productId,
                            String productName) {
}
