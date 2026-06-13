package com.ogidazepam.payment_service.controllers;

import com.ogidazepam.payment_service.config.SecurityConfig;
import com.ogidazepam.payment_service.services.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
@Import(SecurityConfig.class)
public class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentService paymentService;

    @Test
    void shouldReturn201AndPaymentURL() throws Exception {
        String url = "payment-url.com";

        when(paymentService.checkout("test@gmail.com", "stripe", 1L))
                .thenReturn(url);

        mockMvc.perform(post("/api/payments")
                .with(jwt().jwt(jwt -> jwt.subject("test@gmail.com")))
                .param("orderId", "1")
                .param("provider", "stripe"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$").value(url));
    }

    @Test
    void shouldReturn401_whenUserIsUnauthorized_onCheckout() throws Exception {
        mockMvc.perform(post("/api/payments")
                .param("orderId", "1")
                .param("provider", "stripe"))
                .andExpect(status().isUnauthorized());
    }
}
