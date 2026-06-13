package com.ogidazepam.product_service.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ogidazepam.product_service.config.SecurityConfig;
import com.ogidazepam.product_service.models.dtos.ProductResponse;
import com.ogidazepam.product_service.services.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@Import(SecurityConfig.class)
public class ProductInternalControllerTest {

    @MockitoBean
    private ProductService productService;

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
                .price(20.0)
                .quantity(10)
                .build();

        ProductResponse dto2 = ProductResponse.builder()
                .name("product2")
                .description("description2")
                .price(20.0)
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
    void shouldReduceQuantity() throws Exception {
        Map<Long, Integer> productMap = new HashMap<>();
        productMap.put(1L, 10);
        productMap.put(2L, 20);

        mockMvc.perform(post("/internal/products/reduce-quantity")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productMap)))
                .andExpect(status().isOk());
    }
}
