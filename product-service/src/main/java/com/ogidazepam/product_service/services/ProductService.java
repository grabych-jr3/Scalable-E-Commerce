package com.ogidazepam.product_service.services;

import com.ogidazepam.product_service.models.dtos.ProductRequest;
import com.ogidazepam.product_service.models.dtos.ProductReserveRequest;
import com.ogidazepam.product_service.models.dtos.ProductResponse;

import java.util.List;
import java.util.Map;

public interface ProductService {
    List<ProductResponse> findAllProducts();
    ProductResponse findProductById(Long id);
    void saveNewProduct(ProductRequest dto);
    void updateProduct(Long id, ProductRequest dto);
    void deleteProduct(Long id);

    // Internal
    Integer getQuantity(Long id);
    List<ProductResponse> findSpecifiedProducts(List<Long> ids);
    void reserveProduct(List<ProductReserveRequest> reserveRequests);
    void reduceQuantity(Map<Long, Integer> quantityMap);
}
