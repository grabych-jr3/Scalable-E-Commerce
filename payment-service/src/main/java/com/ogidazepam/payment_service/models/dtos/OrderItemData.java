package com.ogidazepam.payment_service.models.dtos;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record OrderItemData(int quantity,
                            BigDecimal unitPrice,
                            Long productId,
                            String productName) {
}
