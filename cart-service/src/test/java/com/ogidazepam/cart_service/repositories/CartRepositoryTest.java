package com.ogidazepam.cart_service.repositories;

import com.ogidazepam.cart_service.models.entities.Cart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class CartRepositoryTest {

    @Autowired
    private CartRepository cartRepository;

    private Cart cart;

    @BeforeEach
    void setUp(){
        this.cart = Cart.builder()
                .customerName("test@gmail.com")
                .build();
    }

    @Test
    void shouldFindCustomerByCustomerName(){
        // Given
        cartRepository.save(cart);

        Cart existing = cartRepository.findByCustomerName("test@gmail.com").get();

        // Then
        assertThat(existing).isNotNull();
        assertThat(existing.getCustomerName()).isEqualTo(cart.getCustomerName());
    }
}
