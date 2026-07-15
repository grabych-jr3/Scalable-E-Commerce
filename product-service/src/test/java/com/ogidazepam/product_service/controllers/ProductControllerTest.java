package com.ogidazepam.product_service.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ogidazepam.product_service.config.SecurityConfig;
import com.ogidazepam.product_service.models.dtos.ProductRequest;
import com.ogidazepam.product_service.models.dtos.ProductResponse;
import com.ogidazepam.product_service.services.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
public class ProductControllerTest {

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private CacheManager cacheManager;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldFindAllProducts() throws Exception {
        // Given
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

        // When
        when(productService.findAllProducts()).thenReturn(dtos);

        // Then
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        verify(productService, times(1)).findAllProducts();
    }

    @Test
    void shouldReturnProductResponse() throws Exception {
        // Given
        ProductResponse dto1 = ProductResponse.builder()
                .name("product1")
                .description("description1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        // When
        when(productService.findProductById(1L)).thenReturn(dto1);

        // Then
        mockMvc.perform(get("/api/products/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("product1"))
                .andExpect(jsonPath("$.description").value("description1"))
                .andExpect(jsonPath("$.price").value(20.0))
                .andExpect(jsonPath("$.quantity").value(10));

        verify(productService, times(1)).findProductById(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldSaveProduct() throws Exception{
        ProductRequest dto = ProductRequest.builder()
                .name("product1")
                .description("description1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        verify(productService, times(1)).saveNewProduct(dto);
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn403_whenCustomerIsNotAdmin_onSave() throws Exception {
        ProductRequest dto = ProductRequest.builder()
                .name("product1")
                .description("description1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());

        verify(productService, never()).saveNewProduct(dto);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldUpdateProduct() throws Exception{
        ProductRequest dto = ProductRequest.builder()
                .name("product1")
                .description("description1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        mockMvc.perform(put("/api/products/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn403_whenCustomerIsNotAdmin_onUpdate() throws Exception{
        ProductRequest dto = ProductRequest.builder()
                .name("product1")
                .description("description1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        mockMvc.perform(put("/api/products/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDeleteProduct() throws Exception{
        mockMvc.perform(delete("/api/products/{id}", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "USER")
    void shouldReturn403_whenCustomerIsNotAdmin_onDelete() throws Exception{
        mockMvc.perform(delete("/api/products/{id}", 1L))
                .andExpect(status().isForbidden());
    }
}
