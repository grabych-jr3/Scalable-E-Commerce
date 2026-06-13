package com.ogidazepam.payment_service.models.dtos;

import lombok.Builder;

@Builder
public record ProductData(Long id,
                          String name,
                          double price,
                          int quantity) {
}
