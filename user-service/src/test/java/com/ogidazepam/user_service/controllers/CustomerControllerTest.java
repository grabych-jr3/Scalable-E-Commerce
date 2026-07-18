package com.ogidazepam.user_service.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ogidazepam.user_service.config.SecurityConfig;
import com.ogidazepam.user_service.models.dtos.CustomerLogin;
import com.ogidazepam.user_service.models.dtos.CustomerRegister;
import com.ogidazepam.user_service.security.CustomUserDetailsService;
import com.ogidazepam.user_service.services.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
@Import(SecurityConfig.class)
public class CustomerControllerTest {

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private CustomerService customerService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldRegisterCustomer() throws Exception {
        // Given
        CustomerRegister dto = CustomerRegister.builder()
                .email("test@gmail.com")
                .password("1234")
                .build();

        // When
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        // Then
        verify(customerService, times(1)).register(dto);
    }

    @Test
    void shouldAuthenticateCustomerAndReturnJwt() throws Exception {
        // Given
        CustomerLogin dto = CustomerLogin.builder()
                .email("test@gmail.com")
                .password("1234")
                .build();

        String jwt = "jwt-token";

        // When
        when(customerService.login(dto)).thenReturn(jwt);

        // Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(jwt));

    }
}
