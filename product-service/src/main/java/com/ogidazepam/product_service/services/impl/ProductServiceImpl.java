package com.ogidazepam.product_service.services.impl;

import com.ogidazepam.product_service.exceptions.ProductOutOfStockException;
import com.ogidazepam.product_service.exceptions.ResourceNotFoundException;
import com.ogidazepam.product_service.models.enums.ReservationStatus;
import com.ogidazepam.product_service.models.dtos.ProductRequest;
import com.ogidazepam.product_service.models.dtos.ProductReserveRequest;
import com.ogidazepam.product_service.models.dtos.ProductResponse;
import com.ogidazepam.product_service.models.entities.InventoryReservation;
import com.ogidazepam.product_service.models.entities.Product;
import com.ogidazepam.product_service.repositories.InventoryReservationRepository;
import com.ogidazepam.product_service.repositories.ProductRepository;
import com.ogidazepam.product_service.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final InventoryReservationRepository inventoryReservationRepository;

    @Override
    public List<ProductResponse> findAllProducts() {
        return productRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public ProductResponse findProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        return toDto(product);
    }

    @Override
    @Transactional
    public void saveNewProduct(ProductRequest dto) {
        Product product = toEntity(dto);
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void updateProduct(Long id, ProductRequest dto) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setPrice(dto.getPrice());
        existing.setQuantity(dto.getQuantity());
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        productRepository.delete(existing);
    }

    @Override
    public Integer getQuantity(Long id){
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        return product.getQuantity();
    }

    @Override
    public List<ProductResponse> findSpecifiedProducts(List<Long> ids) {
        List<Product> products = productRepository.findAllById(ids);

        return products.stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void reserveProduct(List<ProductReserveRequest> reserveRequests) {
        // Each transaction has to obtain locks in the same order
        reserveRequests.sort(Comparator.comparing(ProductReserveRequest::productId));

        List<InventoryReservation> reservations = new ArrayList<>();
        for(ProductReserveRequest request : reserveRequests){
            Product product = productRepository.findByIdWithLock(request.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

            // Перевіряємо кількість товарів
            if(product.getQuantity() < request.quantity()){
                throw new ProductOutOfStockException("Not enough items in stock");
            }

            // Зменшуємо кількість товарів
            product.setQuantity(product.getQuantity() - request.quantity());

            // Створюємо запис резерву товару
            InventoryReservation inventoryReservation = InventoryReservation.builder()
                    .orderId(request.orderId())
                    .product(product)
                    .quantity(request.quantity())
                    .status(ReservationStatus.RESERVED)
                    .expiresAt(LocalDateTime.now().plusMinutes(30))
                    .build();

            reservations.add(inventoryReservation);
        }
        inventoryReservationRepository.saveAll(reservations);
    }

    @Override
    @Transactional
    public void reduceQuantity(Map<Long, Integer> quantityMap){
        List<Product> products = productRepository.findAllById(quantityMap.keySet());

        for (Product product : products){
            product.setQuantity(product.getQuantity() - quantityMap.get(product.getId()));
        }
    }

    private ProductResponse toDto(Product product){
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .build();
    }

    private Product toEntity(ProductRequest dto){
        return Product.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .quantity(dto.getQuantity())
                .build();
    }
}
