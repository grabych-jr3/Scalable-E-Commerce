package com.ogidazepam.order_service.controllers;

import com.ogidazepam.order_service.config.SecurityConfig;
import com.ogidazepam.order_service.models.dtos.OrderResponse;
import com.ogidazepam.order_service.models.enums.OrderStatus;
import com.ogidazepam.order_service.services.OrdersService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@Import(SecurityConfig.class)
public class OrdersControllerTest {

    @MockitoBean
    private OrdersService ordersService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturn200AndOrderResponseList_onFindAllOrders() throws Exception {
        OrderResponse dto1 = OrderResponse.builder()
                .id(1L)
                .orderStatus(OrderStatus.COMPLETED)
                .totalAmount(BigDecimal.valueOf(3650))
                .build();

        OrderResponse dto2 = OrderResponse.builder()
                .id(1L)
                .orderStatus(OrderStatus.PROCESSING)
                .totalAmount(BigDecimal.valueOf(500))
                .build();

        when(ordersService.findAllOrders("test@gmail.com")).thenReturn(List.of(dto1, dto2));

        mockMvc.perform(get("/api/orders")
                .with(jwt().jwt(jwt -> jwt.subject("test@gmail.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].orderStatus").value(dto1.orderStatus().name()))
                .andExpect(jsonPath("$[0].totalAmount").value(dto1.totalAmount()))
                .andExpect(jsonPath("$[1].orderStatus").value(dto2.orderStatus().name()))
                .andExpect(jsonPath("$[1].totalAmount").value(dto2.totalAmount()));
    }

    @Test
    void shouldReturn401_whenUserIsUnauthorized_onFindAllOrders() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn200AndOrderResponse_onFindOrder() throws Exception {
        OrderResponse dto1 = OrderResponse.builder()
                .id(1L)
                .orderStatus(OrderStatus.COMPLETED)
                .totalAmount(BigDecimal.valueOf(3650))
                .build();

        when(ordersService.findOrder(1L, "test@gmail.com")).thenReturn(dto1);

        mockMvc.perform(get("/api/orders/{id}", 1L)
                .with(jwt().jwt(jwt -> jwt.subject("test@gmail.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderStatus").value(dto1.orderStatus().name()))
                .andExpect(jsonPath("$.totalAmount").value(dto1.totalAmount()));
    }

    @Test
    void shouldReturn401_whenUserIsUnauthorized_onFindOrder() throws Exception {
        mockMvc.perform(get("/api/orders/{id}", 1L))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn201_onCreateOrder() throws Exception {
        mockMvc.perform(post("/api/orders")
                .with(jwt().jwt(jwt -> jwt.subject("test@gmail.com"))))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldReturn401_whenUserIsUnauthorized_onCreateOrder() throws Exception {
        mockMvc.perform(post("/api/orders"))
                .andExpect(status().isUnauthorized());
    }
}
