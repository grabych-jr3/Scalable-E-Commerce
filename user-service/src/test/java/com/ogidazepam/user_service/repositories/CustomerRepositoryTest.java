package com.ogidazepam.user_service.repositories;

import com.ogidazepam.user_service.models.entities.Customer;
import com.ogidazepam.user_service.models.enums.UserRole;
import com.ogidazepam.user_service.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class CustomerRepositoryTest {

    @Autowired
    private CustomerRepository customerRepository;

    private Customer customer;

    @BeforeEach
    void setUp(){
        customer = Customer.builder()
                .email("test@gmail.com")
                .password("1234")
                .role(UserRole.USER)
                .build();
    }

    @Test
    void findByEmail_shouldReturnCustomer(){
        // Given
        customerRepository.save(customer);
        // When
        Customer existed = customerRepository.findByEmail("test@gmail.com").get();

        // Then
        assertThat(existed).isNotNull();
        assertThat(existed.getEmail()).isEqualTo(customer.getEmail());
        assertThat(existed.getPassword()).isEqualTo(customer.getPassword());
    }

    @Test
    void existsByEmail_shouldReturnTrue(){
        // Given
        customerRepository.save(customer);

        // When
        boolean doesExist = customerRepository.existsByEmail("test@gmail.com");

        // Then
        assertThat(doesExist).isEqualTo(true);
    }

    @Test
    void existsByEmail_shouldReturnFalse(){
        // When
        boolean doesExist = customerRepository.existsByEmail("none@gmail.com");

        // Then
        assertThat(doesExist).isEqualTo(false);
    }
}
