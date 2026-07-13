package com.ogidazepam.cart_service.models.dtos;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record ProductData(Long id,
                          BigDecimal price,
                          Integer quantity,
                          String name) {
}
