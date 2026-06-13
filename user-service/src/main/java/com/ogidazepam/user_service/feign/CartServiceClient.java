package com.ogidazepam.user_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "cart-service")
public interface CartServiceClient {

    @PostMapping("/internal/carts/create-cart")
    void createCart(@RequestParam String username);
}
