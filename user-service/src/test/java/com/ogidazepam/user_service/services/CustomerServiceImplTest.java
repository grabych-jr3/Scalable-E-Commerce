package com.ogidazepam.user_service.services;

import com.ogidazepam.user_service.exceptions.EmailAlreadyExistsException;
import com.ogidazepam.user_service.feign.CartServiceClient;
import com.ogidazepam.user_service.models.dtos.CustomerLogin;
import com.ogidazepam.user_service.models.dtos.CustomerRegister;
import com.ogidazepam.user_service.models.entities.Customer;
import com.ogidazepam.user_service.models.enums.UserRole;
import com.ogidazepam.user_service.repository.CustomerRepository;
import com.ogidazepam.user_service.security.CustomUserDetails;
import com.ogidazepam.user_service.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceImplTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CartServiceClient cartServiceClient;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @Captor
    private ArgumentCaptor<Customer> customerArgumentCaptor;

    @Test
    void shouldRegisterUser(){
        // Given
        CustomerRegister dto = CustomerRegister.builder()
                .email("test@gmail.com")
                .password("1234")
                .firstName("firstName")
                .lastName("lastName")
                .build();

        when(customerRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encoded");

        // When
        customerService.register(dto);

        // Then
        verify(customerRepository, times(1)).existsByEmail(dto.getEmail());

        verify(customerRepository, times(1)).save(customerArgumentCaptor.capture());

        Customer customer = customerArgumentCaptor.getValue();
        assertThat(customer).isNotNull();
        assertThat(customer.getEmail()).isEqualTo(dto.getEmail());
        assertThat(customer.getPassword()).isEqualTo("encoded");
        assertThat(customer.getFirstName()).isEqualTo(dto.getFirstName());
        assertThat(customer.getLastName()).isEqualTo(dto.getLastName());
        assertThat(customer.getRole()).isEqualTo(UserRole.USER);

        verify(cartServiceClient, times(1)).createCart(customer.getEmail());
    }

    @Test
    void shouldThrowException_whenCustomerAlreadyExists(){
        // Given
        CustomerRegister dto = CustomerRegister.builder()
                .email("test@gmail.com")
                .password("1234")
                .firstName("firstName")
                .lastName("lastName")
                .build();

        when(customerRepository.existsByEmail(dto.getEmail())).thenReturn(true);

        // When & Then
        assertThrows(EmailAlreadyExistsException.class, () -> customerService.register(dto));

        verify(customerRepository, never()).save(any());
        verify(cartServiceClient, never()).createCart(any());
    }

    @Test
    void shouldSignInCustomer(){
        // Given
        CustomerLogin dto = CustomerLogin.builder()
                .email("test@gmail.com")
                .password("1234")
                .build();

        Customer customer = Customer.builder()
                .email("test@gmail.com")
                .password("1234")
                .role(UserRole.USER)
                .build();

        CustomUserDetails userDetails = new CustomUserDetails(customer);

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );

        String jwt = "jwt-token";

        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(jwtService.generateToken(userDetails)).thenReturn(jwt);

        // When
        String result = customerService.login(dto);

        // Then
        assertThat(result).isEqualTo(jwt);
    }
}
