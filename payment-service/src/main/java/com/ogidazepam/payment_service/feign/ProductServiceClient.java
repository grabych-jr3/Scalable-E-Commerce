package com.ogidazepam.payment_service.feign;

import com.ogidazepam.payment_service.models.dtos.ProductData;
import com.ogidazepam.payment_service.models.dtos.ProductReserveRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "product-service")
public interface ProductServiceClient {

    @GetMapping("/internal/products/get-specified-products")
    List<ProductData> getSpecifiedProducts(@RequestParam List<Long> ids);

    @PostMapping("/internal/products/reduce-quantity")
    void reduceQuantity(@RequestBody Map<Long, Integer> productMap);

    @PostMapping("/internal/products/confirm-selling")
    void confirmSelling(@RequestParam Long orderId);

    @PostMapping("/internal/products/reserve")
    void reserve(@RequestBody List<ProductReserveRequest> requests);
}
