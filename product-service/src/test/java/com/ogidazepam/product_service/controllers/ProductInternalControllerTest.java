package com.ogidazepam.product_service.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ogidazepam.product_service.config.SecurityConfig;
import com.ogidazepam.product_service.models.dtos.ProductReserveRequest;
import com.ogidazepam.product_service.models.dtos.ProductResponse;
import com.ogidazepam.product_service.services.InventoryReservationService;
import com.ogidazepam.product_service.services.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductInternalController.class)
@Import(SecurityConfig.class)
public class ProductInternalControllerTest {

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private InventoryReservationService inventoryReservationService;

    @MockitoBean
    private CacheManager cacheManager;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldGetQuantity() throws Exception {
        // Given
        int quantity = 10;

        when(productService.getQuantity(1L)).thenReturn(quantity);

        // When Then
        mockMvc.perform(get("/internal/products/{id}/get-quantity", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(quantity));

        verify(productService, times(1)).getQuantity(1L);
    }

    @Test
    void shouldGetSpecifiedProducts() throws Exception {
        // Given
        List<Long> ids  = List.of(1L, 2L);

        ProductResponse dto1 = ProductResponse.builder()
                .name("product1")
                .description("description1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        ProductResponse dto2 = ProductResponse.builder()
                .name("product2")
                .description("description2")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();


        List<ProductResponse> dtos = List.of(dto1, dto2);

        when(productService.findSpecifiedProducts(ids)).thenReturn(dtos);

        mockMvc.perform(get("/internal/products/get-specified-products")
                .param("ids", "1", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value(dto1.getName()))
                .andExpect(jsonPath("$[1].name").value(dto2.getName()));

        verify(productService, times(1)).findSpecifiedProducts(ids);
    }

    @Test
    void shouldReturnOk_onReserveProducts() throws Exception{
        // Given
        ProductReserveRequest reserveRequest1 = ProductReserveRequest.builder()
                .productId(1L)
                .orderId(2L)
                .quantity(2)
                .build();

        ProductReserveRequest reserveRequest2 = ProductReserveRequest.builder()
                .productId(2L)
                .orderId(1L)
                .quantity(1)
                .build();

        List<ProductReserveRequest> requests = List.of(reserveRequest1, reserveRequest2);

        // When & Then
        mockMvc.perform(post("/internal/products/reserve")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requests)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnOkOnConfirmSelling() throws Exception{
        // When & Then
        mockMvc.perform(post("/internal/products/confirm-selling")
                .param("orderId", "1"))
                .andExpect(status().isOk());
    }
}
