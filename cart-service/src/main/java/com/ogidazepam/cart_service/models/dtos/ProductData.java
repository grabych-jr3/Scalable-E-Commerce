package com.ogidazepam.cart_service.models.dtos;

import lombok.Builder;

@Builder
public record ProductData(Long id,
                          Double price,
                          Integer quantity,
                          String name) {
}
