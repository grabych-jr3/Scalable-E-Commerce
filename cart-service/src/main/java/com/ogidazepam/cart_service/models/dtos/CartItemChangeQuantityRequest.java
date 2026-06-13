package com.ogidazepam.cart_service.models.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record CartItemChangeQuantityRequest(@NotNull(message = "Cart item id is required") Long cartItemId,
                                            @NotNull(message = "Quantity is required")
                                            @Min(value = 1, message = "Quantity must be bigger than 0")
                                            Integer quantity) {
}
