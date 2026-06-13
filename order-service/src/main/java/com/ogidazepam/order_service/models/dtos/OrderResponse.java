package com.ogidazepam.order_service.models.dtos;

import com.ogidazepam.order_service.models.enums.OrderStatus;
import lombok.Builder;

import java.time.Instant;
import java.util.List;

@Builder
public record OrderResponse(Long id,
                            OrderStatus orderStatus,
                            Double totalAmount,
                            Instant createdAt,
                            List<OrderItemResponse> orderItems) {
}
