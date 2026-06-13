package com.ogidazepam.order_service.feign;

import com.ogidazepam.order_service.models.dtos.CartItemData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "cart-service")
public interface CartServiceClient {

    @GetMapping("/internal/carts/get-cart-items")
    List<CartItemData> getCartItems(@RequestParam String username);
}
