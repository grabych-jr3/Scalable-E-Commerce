package com.ogidazepam.payment_service.models.dtos;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record ProductData(Long id,
                          String name,
                          BigDecimal price,
                          int quantity) {
}
