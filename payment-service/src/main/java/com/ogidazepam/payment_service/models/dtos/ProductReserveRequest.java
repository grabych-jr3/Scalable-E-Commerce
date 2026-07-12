package com.ogidazepam.payment_service.models.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ProductReserveRequest(
        @JsonProperty("orderId") Long orderId,
        @JsonProperty("productId") Long productId,
        @JsonProperty("quantity") Integer quantity) {
}
