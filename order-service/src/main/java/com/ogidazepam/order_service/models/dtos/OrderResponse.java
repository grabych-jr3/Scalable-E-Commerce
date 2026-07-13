package com.ogidazepam.order_service.models.dtos;

import com.ogidazepam.order_service.models.enums.OrderStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Builder
public record OrderResponse(Long id,
                            OrderStatus orderStatus,
                            BigDecimal totalAmount,
                            Instant createdAt,
                            List<OrderItemResponse> orderItems) {
}
