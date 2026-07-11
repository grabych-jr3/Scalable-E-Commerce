package com.ogidazepam.order_service.feign;

import com.ogidazepam.order_service.models.dtos.ProductReserveRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "product-service")
public interface ProductServiceClient {

    @PostMapping("/internal/products/reserve")
    void reserve(@RequestBody List<ProductReserveRequest> requests);
}
