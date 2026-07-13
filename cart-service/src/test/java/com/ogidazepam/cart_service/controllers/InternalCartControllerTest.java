package com.ogidazepam.cart_service.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ogidazepam.cart_service.config.SecurityConfig;
import com.ogidazepam.cart_service.models.dtos.CartItemResponse;
import com.ogidazepam.cart_service.services.CartService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InternalCartController.class)
@Import(SecurityConfig.class)
public class InternalCartControllerTest {

    @MockitoBean
    private CartService cartService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateCart() throws Exception {
        mockMvc.perform(post("/internal/carts/create-cart")
                .param("username", "test@gmail.com"))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldFindCartItems() throws Exception {
        CartItemResponse dto1 = CartItemResponse.builder()
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .productId(1L)
                .productName("name1")
                .build();

        CartItemResponse dto2 = CartItemResponse.builder()
                .price(BigDecimal.valueOf(10))
                .quantity(20)
                .productId(2L)
                .productName("name2")
                .build();

        when(cartService.getCartItems("test@gmail.com")).thenReturn(List.of(dto1, dto2));

        mockMvc.perform(get("/internal/carts/get-cart-items")
                .param("username", "test@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].price").value(20.0))
                .andExpect(jsonPath("$[0].quantity").value(10))
                .andExpect(jsonPath("$[0].productId").value(1L))
                .andExpect(jsonPath("$[0].productName").value("name1"))
                .andExpect(jsonPath("$[1].price").value(10.0))
                .andExpect(jsonPath("$[1].quantity").value(20))
                .andExpect(jsonPath("$[1].productId").value(2L))
                .andExpect(jsonPath("$[1].productName").value("name2"));
    }
}
