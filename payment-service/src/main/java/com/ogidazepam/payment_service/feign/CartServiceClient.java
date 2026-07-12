package com.ogidazepam.payment_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "cart-service")
public interface CartServiceClient {

    @DeleteMapping("/internal/carts/clear-cart")
    void clearCart(@RequestParam String username);
}
