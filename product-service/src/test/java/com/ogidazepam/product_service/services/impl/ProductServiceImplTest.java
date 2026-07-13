package com.ogidazepam.product_service.services.impl;

import com.ogidazepam.product_service.exceptions.ProductOutOfStockException;
import com.ogidazepam.product_service.exceptions.ResourceNotFoundException;
import com.ogidazepam.product_service.models.dtos.ProductRequest;
import com.ogidazepam.product_service.models.dtos.ProductReserveRequest;
import com.ogidazepam.product_service.models.dtos.ProductResponse;
import com.ogidazepam.product_service.models.entities.InventoryReservation;
import com.ogidazepam.product_service.models.entities.Product;
import com.ogidazepam.product_service.models.enums.ReservationStatus;
import com.ogidazepam.product_service.repositories.InventoryReservationRepository;
import com.ogidazepam.product_service.repositories.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryReservationRepository reservationRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private ProductRequest productRequest;

    private Product product1;
    private Product product2;

    private ProductResponse productResponse1;
    private ProductResponse productResponse2;

    @Captor
    private ArgumentCaptor<Product> productArgumentCaptor;

    @Captor
    private ArgumentCaptor<List<InventoryReservation>> listArgumentCaptor;

    @BeforeEach
    void setUp(){
        productRequest = ProductRequest.builder()
                .name("name1")
                .description("desc1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        productResponse1 = ProductResponse.builder()
                .name("name1")
                .description("desc1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        productResponse2 = ProductResponse.builder()
                .name("name2")
                .description("desc2")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        product1 = Product.builder()
                .name("name1")
                .description("desc1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        product2 = Product.builder()
                .name("name2")
                .description("desc2")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();
    }

    @Test
    void shouldFindAllProducts(){
        // Given
        List<Product> products = List.of(product1, product2);

        when(productRepository.findAll()).thenReturn(products);

        // When
        List<ProductResponse> result = productService.findAllProducts();

        // Then
        assertThat(result.size()).isEqualTo(2);

        assertThat(result.get(0).getName()).isEqualTo(productResponse1.getName());
        assertThat(result.get(0).getDescription()).isEqualTo(productResponse1.getDescription());
        assertThat(result.get(0).getPrice()).isEqualTo(productResponse1.getPrice());
        assertThat(result.get(0).getQuantity()).isEqualTo(productResponse1.getQuantity());

        assertThat(result.get(1).getName()).isEqualTo(productResponse2.getName());
        assertThat(result.get(1).getDescription()).isEqualTo(productResponse2.getDescription());
        assertThat(result.get(1).getPrice()).isEqualTo(productResponse2.getPrice());
        assertThat(result.get(1).getQuantity()).isEqualTo(productResponse2.getQuantity());

        verify(productRepository, times(1)).findAll();
    }

    @Test
    void shouldReturnProductResponse_whenProductExists(){
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));

        // When
        ProductResponse productResponse = productService.findProductById(1L);

        // Then
        assertThat(productResponse).isNotNull();
        assertThat(productResponse.getName()).isEqualTo(product1.getName());
        assertThat(productResponse.getDescription()).isEqualTo(product1.getDescription());
        assertThat(productResponse.getPrice()).isEqualTo(product1.getPrice());
        assertThat(productResponse.getQuantity()).isEqualTo(product1.getQuantity());

        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowException_whenProductNotFound(){
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.findProductById(1L));

        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void shouldSaveProduct(){
        // When
        productService.saveNewProduct(productRequest);

        // Then
        verify(productRepository, times(1)).save(productArgumentCaptor.capture());

        Product product = productArgumentCaptor.getValue();

        assertThat(product).isNotNull();
        assertThat(product.getName()).isEqualTo(productRequest.getName());
        assertThat(product.getDescription()).isEqualTo(productRequest.getDescription());
        assertThat(product.getPrice()).isEqualTo(productRequest.getPrice());
        assertThat(product.getQuantity()).isEqualTo(productRequest.getQuantity());
    }

    @Test
    void shouldUpdateProduct_whenProductExists(){
        // Given
        ProductRequest dto = ProductRequest.builder()
                .name("changedName")
                .description("changedDescription")
                .price(BigDecimal.valueOf(10))
                .quantity(20)
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));

        // When
        productService.updateProduct(1L, dto);

        // Then
        assertThat(product1.getName()).isEqualTo(dto.getName());
        assertThat(product1.getDescription()).isEqualTo(dto.getDescription());
        assertThat(product1.getPrice()).isEqualTo(dto.getPrice());
        assertThat(product1.getQuantity()).isEqualTo(dto.getQuantity());

        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowException_whenProductNotFound_onUpdateProduct(){
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.updateProduct(1L,productRequest));

        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void shouldDeleteProduct_whenProductExists(){
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));

        // When
        productService.deleteProduct(1L);

        // Then
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).delete(product1);
    }

    @Test
    void shouldThrowException_whenProductNotFound_onDeleteProduct(){
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // When
        assertThrows(ResourceNotFoundException.class, () -> productService.deleteProduct(1L));

        // Then
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    void shouldGetQuantity(){
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));

        // When
        Integer quantity = productService.getQuantity(1L);

        // Then
        assertThat(quantity).isEqualTo(product1.getQuantity());

        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void shouldFindSpecifiedProducts(){
        // Given
        List<Long> ids = List.of(1L, 2L);
        List<Product> products = List.of(product1, product2);

        when(productRepository.findAllById(ids)).thenReturn(products);

        // When
        List<ProductResponse> result = productService.findSpecifiedProducts(ids);

        // Then
        assertThat(result.size()).isEqualTo(2);

        assertThat(result.get(0).getName()).isEqualTo(productResponse1.getName());
        assertThat(result.get(0).getDescription()).isEqualTo(productResponse1.getDescription());
        assertThat(result.get(0).getPrice()).isEqualTo(productResponse1.getPrice());
        assertThat(result.get(0).getQuantity()).isEqualTo(productResponse1.getQuantity());

        assertThat(result.get(1).getName()).isEqualTo(productResponse2.getName());
        assertThat(result.get(1).getDescription()).isEqualTo(productResponse2.getDescription());
        assertThat(result.get(1).getPrice()).isEqualTo(productResponse2.getPrice());
        assertThat(result.get(1).getQuantity()).isEqualTo(productResponse2.getQuantity());

        verify(productRepository, times(1)).findAllById(List.of(1L, 2L));
    }

    @Test
    void shouldReserveProducts(){
        // Given
        Product product = Product.builder()
                .id(1L)
                .quantity(10)
                .build();

        ProductReserveRequest request = ProductReserveRequest.builder()
                .orderId(100L)
                .productId(1L)
                .quantity(3)
                .build();

        when(productRepository.findByIdWithLock(1L))
                .thenReturn(Optional.of(product));

        // When
        productService.reserveProduct(new ArrayList<>(List.of(request)));

        // Then
        assertThat(product.getQuantity()).isEqualTo(7);

        verify(reservationRepository, times(1))
                .saveAll(listArgumentCaptor.capture());

        List<InventoryReservation> reservations = listArgumentCaptor.getValue();

        assertThat(reservations.size()).isEqualTo(1);

        InventoryReservation inventoryReservation = reservations.getFirst();

        assertThat(inventoryReservation.getOrderId()).isEqualTo(100L);
        assertThat(inventoryReservation.getQuantity()).isEqualTo(3);
        assertThat(inventoryReservation.getProduct()).isEqualTo(product);
        assertThat(inventoryReservation.getStatus()).isEqualTo(ReservationStatus.RESERVED);
    }

    @Test
    void shouldThrowException_whenProductNotFound_onReserveProduct(){
        // Given
        ProductReserveRequest request = ProductReserveRequest.builder()
                .orderId(1L)
                .productId(1L)
                .quantity(2)
                .build();

        when(productRepository.findByIdWithLock(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.reserveProduct(new ArrayList<>(List.of(request))))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Product not found");
    }

    @Test
    void shouldThrowException_whenProductOutOfStock_onReserveProduct(){
        // Given
        Product product = Product.builder()
                .id(1L)
                .quantity(10)
                .build();

        ProductReserveRequest request = ProductReserveRequest.builder()
                .orderId(1L)
                .productId(1L)
                .quantity(12)
                .build();

        when(productRepository.findByIdWithLock(1L))
                .thenReturn(Optional.of(product));

        // Then
        assertThatThrownBy(() -> productService.reserveProduct(new ArrayList<>(List.of(request))))
                .isInstanceOf(ProductOutOfStockException.class)
                .hasMessage("Not enough items in stock");

        verify(reservationRepository, never()).saveAll(anyList());
    }

    @Test
    void shouldLockProductsInAscendingOrder_onReserveProduct(){
        // Given
        Product product1 = Product.builder()
                .id(1L)
                .quantity(10)
                .build();

        Product product2 = Product.builder()
                .id(2L)
                .quantity(10)
                .build();

        ProductReserveRequest request2 = ProductReserveRequest.builder()
                .productId(2L)
                .orderId(1L)
                .quantity(1)
                .build();

        ProductReserveRequest request1 = ProductReserveRequest.builder()
                .productId(1L)
                .orderId(1L)
                .quantity(1)
                .build();

        when(productRepository.findByIdWithLock(1L))
                .thenReturn(Optional.of(product1));

        when(productRepository.findByIdWithLock(2L))
                .thenReturn(Optional.of(product2));

        // When
        productService.reserveProduct(
                new ArrayList<>(List.of(request2, request1))
        );

        // Then
        InOrder inOrder = inOrder(productRepository);
        inOrder.verify(productRepository).findByIdWithLock(1L);
        inOrder.verify(productRepository).findByIdWithLock(2L);
    }
}
