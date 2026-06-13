package com.ogidazepam.cart_service.feign;

import com.ogidazepam.cart_service.models.dtos.ProductData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service")
public interface ProductServiceClient {

    @GetMapping("/internal/products/{id}/get-quantity")
    Integer getQuantity(@PathVariable Long id);

    @GetMapping("/api/products/{id}")
    ProductData retrieveProduct(@PathVariable Long id);
}