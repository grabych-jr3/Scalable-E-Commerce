package com.ogidazepam.cart_service.repositories;

import com.ogidazepam.cart_service.models.entities.Cart;
import com.ogidazepam.cart_service.models.entities.CartItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class CartItemRepositoryTest {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private CartRepository cartRepository;

    private CartItem cartItem;
    private Cart cart;

    @BeforeEach
    void setUp(){
        this.cart = Cart.builder()
                .customerName("test@gmail.com")
                .build();

        this.cartItem = CartItem.builder()
                .cart(cart)
                .productId(1L)
                .productName("product1")
                .price(BigDecimal.valueOf(20))
                .quantity(3)
                .build();

        this.cart.setCartItems(List.of(this.cartItem));

        cartRepository.save(cart);
        cartItemRepository.save(cartItem);
    }


    @Test
    void shouldFindCartItemByIdAndCustomerName(){
        CartItem ci = cartItemRepository.findByIdAndCartCustomerName(cartItem.getId(), cart.getCustomerName()).get();

        assertThat(ci).isNotNull();
        assertThat(ci.getCart()).isEqualTo(cartItem.getCart());
        assertThat(ci.getPrice()).isEqualTo(cartItem.getPrice());
        assertThat(ci.getQuantity()).isEqualTo(cartItem.getQuantity());
        assertThat(ci.getProductId()).isEqualTo(cartItem.getProductId());
        assertThat(ci.getProductName()).isEqualTo(cartItem.getProductName());
    }

    @Test
    void shouldFindCartItemByCartIdAndProductId(){
        CartItem ci = cartItemRepository.findByCartIdAndProductId(1L, 1L).get();

        assertThat(ci).isNotNull();
        assertThat(ci.getCart()).isEqualTo(cartItem.getCart());
        assertThat(ci.getPrice()).isEqualTo(cartItem.getPrice());
        assertThat(ci.getQuantity()).isEqualTo(cartItem.getQuantity());
        assertThat(ci.getProductId()).isEqualTo(cartItem.getProductId());
        assertThat(ci.getProductName()).isEqualTo(cartItem.getProductName());
    }
}
