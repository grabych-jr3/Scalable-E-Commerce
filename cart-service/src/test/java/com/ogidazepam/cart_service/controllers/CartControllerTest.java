package com.ogidazepam.cart_service.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ogidazepam.cart_service.config.SecurityConfig;
import com.ogidazepam.cart_service.models.dtos.CartItemChangeQuantityRequest;
import com.ogidazepam.cart_service.models.dtos.CartItemRequest;
import com.ogidazepam.cart_service.models.dtos.CartItemResponse;
import com.ogidazepam.cart_service.models.dtos.CartResponse;
import com.ogidazepam.cart_service.services.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CartController.class)
@Import(SecurityConfig.class)
public class CartControllerTest {

    @MockitoBean
    private CartService cartService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private CartItemRequest cartItemRequest;
    private CartItemChangeQuantityRequest cartItemChangeQuantityRequest;
    private CartResponse cartResponse;
    private CartItemResponse cartItemResponse;

    @BeforeEach
    void setUp(){
        this.cartItemRequest = CartItemRequest.builder()
                .productId(1L)
                .quantity(10)
                .build();

        this.cartItemChangeQuantityRequest = CartItemChangeQuantityRequest.builder()
                .cartItemId(1L)
                .quantity(10)
                .build();

        this.cartItemResponse = CartItemResponse.builder()
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .id(1L)
                .productName("productName")
                .productId(1L)
                .build();

        this.cartResponse = CartResponse.builder()
                .customerName("test@gmail.com")
                .id(1L)
                .cartItems(List.of(cartItemResponse))
                .build();
    }

    @Test
    void shouldReturnCart() throws Exception {

        when(cartService.getCart("test@gmail.com")).thenReturn(cartResponse);

        mockMvc.perform(get("/api/carts/get-cart")
                .with(jwt().jwt(jwt -> jwt.subject("test@gmail.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value(cartResponse.customerName()))
                .andExpect(jsonPath("$.cartItems.length()").value(1));
    }

    @Test
    void shouldReturn401_whenUserUnauthorized_onGetCart() throws Exception {
        when(cartService.getCart("test@gmail.com")).thenReturn(cartResponse);

        mockMvc.perform(get("/api/carts/get-cart"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAddToCart() throws Exception {
        mockMvc.perform(post("/api/carts/add-to-cart")
                        .with(jwt().jwt(jwt -> jwt.subject("test@gmail.com")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cartItemRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn401_whenUserUnauthorized_onAddToCart() throws Exception{
        mockMvc.perform(post("/api/carts/add-to-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cartItemRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldChangeQuantity() throws Exception {
        mockMvc.perform(patch("/api/carts/change-quantity")
                .with(jwt().jwt(jwt -> jwt.subject("test@gmail.com")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(cartItemChangeQuantityRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn401_whenUserUnauthorized_onChangeQuantity() throws Exception{
        mockMvc.perform(patch("/api/carts/change-quantity")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cartItemChangeQuantityRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldClearTheCart() throws Exception{
        mockMvc.perform(delete("/api/carts/clear-cart")
                .with(jwt().jwt(jwt -> jwt.subject("test@gmail.com"))))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn401_whenUserUnauthorized_onClearCart() throws Exception{
        mockMvc.perform(patch("/api/carts/clear-cart")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cartItemChangeQuantityRequest)))
                .andExpect(status().isUnauthorized());
    }
}
