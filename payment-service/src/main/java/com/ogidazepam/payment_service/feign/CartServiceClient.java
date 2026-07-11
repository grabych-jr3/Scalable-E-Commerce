package com.ogidazepam.payment_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "cart-service")
public interface CartServiceClient {

    @PostMapping("/api/carts/clear-cart")
    void clearCart();
}
