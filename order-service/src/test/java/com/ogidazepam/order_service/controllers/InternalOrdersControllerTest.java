package com.ogidazepam.order_service.controllers;

import com.ogidazepam.order_service.config.SecurityConfig;
import com.ogidazepam.order_service.models.dtos.OrderItemResponse;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InternalOrderController.class)
@Import(SecurityConfig.class)
public class InternalOrdersControllerTest {

    @MockitoBean
    private OrdersService ordersService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturn200AndOrderItemResponseList() throws Exception {
        OrderItemResponse dto1 = OrderItemResponse.builder()
                .productName("name1")
                .productId(1L)
                .quantity(10)
                .unitPrice(BigDecimal.valueOf(20))
                .build();

        OrderItemResponse dto2 = OrderItemResponse.builder()
                .productName("name2")
                .productId(2L)
                .quantity(20)
                .unitPrice(BigDecimal.valueOf(10))
                .build();

        when(ordersService.getOrderItems(1L)).thenReturn(List.of(dto1, dto2));

        mockMvc.perform(get("/internal/orders/get-order-items")
                .param("orderId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].productName").value(dto1.productName()))
                .andExpect(jsonPath("$[0].productId").value(dto1.productId()))
                .andExpect(jsonPath("$[0].quantity").value(dto1.quantity()))
                .andExpect(jsonPath("$[0].unitPrice").value(dto1.unitPrice()))
                .andExpect(jsonPath("$[1].productName").value(dto2.productName()))
                .andExpect(jsonPath("$[1].productId").value(dto2.productId()))
                .andExpect(jsonPath("$[1].unitPrice").value(dto2.unitPrice()))
                .andExpect(jsonPath("$[1].quantity").value(dto2.quantity()));
    }

    @Test
    void shouldReturn200AndOrderStatus() throws Exception {
        when(ordersService.getOrderStatus(1L)).thenReturn("CO");
        mockMvc.perform(get("/internal/orders/get-status")
                        .param("orderId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("CO"));
    }

    @Test
    void shouldReturn200AndCompleteOrder() throws Exception {
        mockMvc.perform(post("/internal/orders/complete-order")
                        .param("orderId", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn200AndFailOrder() throws Exception {
        mockMvc.perform(post("/internal/orders/fail-order")
                .param("orderId", "1"))
                .andExpect(status().isOk());
    }
}
