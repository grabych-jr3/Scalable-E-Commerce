package com.ogidazepam.payment_service.feign;

import com.ogidazepam.payment_service.models.dtos.OrderItemData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "order-service")
public interface OrderServiceClient {

    @GetMapping("/internal/orders/get-order-items")
    List<OrderItemData> getOrderItems(@RequestParam Long orderId);

    @GetMapping("/internal/orders/get-status")
    String getOrderStatus(@RequestParam Long orderId);

    @PostMapping("/internal/orders/complete-order")
    void completeOrder(@RequestParam Long orderId);

    @PostMapping("/internal/orders/fail-order")
    void failOrder(@RequestParam Long orderId);
}
