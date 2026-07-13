package com.ogidazepam.cart_service.services;

import com.ogidazepam.cart_service.exceptions.ProductOutOfStockException;
import com.ogidazepam.cart_service.exceptions.ResourceNotFoundException;
import com.ogidazepam.cart_service.feign.ProductServiceClient;
import com.ogidazepam.cart_service.models.dtos.*;
import com.ogidazepam.cart_service.models.entities.Cart;
import com.ogidazepam.cart_service.models.entities.CartItem;
import com.ogidazepam.cart_service.repositories.CartItemRepository;
import com.ogidazepam.cart_service.repositories.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductServiceClient productServiceClient;

    @InjectMocks
    private CartServiceImpl cartService;

    @Captor
    private ArgumentCaptor<Cart> cartArgumentCaptor;

    @Captor
    private ArgumentCaptor<CartItem> cartItemArgumentCaptor;

    @Test
    void shouldAddToCart(){
        // Given
        String username = "test@gmail.com";

        // When
        cartService.createCart(username);

        // Then
        verify(cartRepository, times(1)).save(cartArgumentCaptor.capture());

        Cart cart = cartArgumentCaptor.getValue();
        assertThat(cart).isNotNull();
        assertThat(cart.getCustomerName()).isEqualTo(username);
    }

    @Test
    void shouldThrowException_whenProductOutOfStock_onAddToCart(){
        // Given
        CartItemRequest cartItemRequest = CartItemRequest.builder()
                .productId(1L)
                .quantity(11)
                .build();

        ProductData productData = ProductData.builder()
                .id(1L)
                .name("name1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        when(productServiceClient.retrieveProduct(productData.id())).thenReturn(productData);

        // Then
        assertThrows(ProductOutOfStockException.class,
                () -> cartService.addToCart(cartItemRequest, "test@gmail.com"));

        verify(productServiceClient, times(1)).retrieveProduct(1L);
        verify(cartItemRepository, never()).save(any());
    }

    @Test
    void shouldThrowException_whenCartNotFound_onAddToCart(){
        // Given
        CartItemRequest cartItemRequest = CartItemRequest.builder()
                .productId(1L)
                .quantity(1)
                .build();

        ProductData productData = ProductData.builder()
                .id(1L)
                .name("name1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        when(productServiceClient.retrieveProduct(productData.id())).thenReturn(productData);
        when(cartRepository.findByCustomerName("wrong@gmail.com")).thenReturn(Optional.empty());

        // Then
        assertThrows(ResourceNotFoundException.class,
                () -> cartService.addToCart(cartItemRequest, "wrong@gmail.com"));

        verify(productServiceClient, times(1)).retrieveProduct(1L);
        verify(cartRepository, times(1)).findByCustomerName("wrong@gmail.com");
        verify(cartItemRepository, never()).save(any());
    }

    @Test
    void shouldThrowException_whenTotalCartItemQuantityIsBiggerThanProductQuantity_onAddToCart(){
        // Given
        CartItemRequest cartItemRequest = CartItemRequest.builder()
                .productId(1L)
                .quantity(10)
                .build();

        ProductData productData = ProductData.builder()
                .id(1L)
                .name("name1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        Cart cart = Cart.builder()
                .id(1L)
                .customerName("test@gmail.com")
                .build();

        CartItem cartItem = CartItem
                .builder()
                .id(1L)
                .price(BigDecimal.valueOf(20))
                .productName("name1")
                .quantity(1)
                .cart(cart)
                .build();

        when(productServiceClient.retrieveProduct(productData.id())).thenReturn(productData);
        when(cartRepository.findByCustomerName("test@gmail.com")).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.of(cartItem));

        // Then
        assertThrows(ProductOutOfStockException.class,
                () -> cartService.addToCart(cartItemRequest, "test@gmail.com"));

        verify(productServiceClient, times(1)).retrieveProduct(1L);
        verify(cartRepository, times(1)).findByCustomerName("test@gmail.com");
        verify(cartItemRepository, times(1)).findByCartIdAndProductId(1L, 1L);
        verify(cartItemRepository, never()).save(any());
    }

    @Test
    void shouldIncreaseItemQuantity_whenItemExists_onAddToCart(){
        // Given
        CartItemRequest cartItemRequest = CartItemRequest.builder()
                .productId(1L)
                .quantity(1)
                .build();

        ProductData productData = ProductData.builder()
                .id(1L)
                .name("name1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        Cart cart = Cart.builder()
                .id(1L)
                .customerName("test@gmail.com")
                .build();

        CartItem cartItem = CartItem
                .builder()
                .id(1L)
                .price(BigDecimal.valueOf(20))
                .productName("name1")
                .quantity(1)
                .cart(cart)
                .build();

        when(productServiceClient.retrieveProduct(productData.id())).thenReturn(productData);
        when(cartRepository.findByCustomerName("test@gmail.com")).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.of(cartItem));

        // When
        cartService.addToCart(cartItemRequest, "test@gmail.com");

        // Then
        assertThat(cartItem.getQuantity()).isEqualTo(2);

        verify(productServiceClient, times(1)).retrieveProduct(1L);
        verify(cartRepository, times(1)).findByCustomerName("test@gmail.com");
        verify(cartItemRepository, times(1)).findByCartIdAndProductId(1L, 1L);
        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    void shouldCreateItem_whenItemDoesntExist_onAddToCart(){
        // Given
        CartItemRequest cartItemRequest = CartItemRequest.builder()
                .productId(1L)
                .quantity(1)
                .build();

        ProductData productData = ProductData.builder()
                .id(1L)
                .name("name1")
                .price(BigDecimal.valueOf(20))
                .quantity(10)
                .build();

        Cart cart = Cart.builder()
                .id(1L)
                .customerName("test@gmail.com")
                .build();

        when(productServiceClient.retrieveProduct(productData.id())).thenReturn(productData);
        when(cartRepository.findByCustomerName("test@gmail.com")).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 1L)).thenReturn(Optional.empty());

        // When
        cartService.addToCart(cartItemRequest, "test@gmail.com");

        // Then
        verify(cartItemRepository, times(1)).save(cartItemArgumentCaptor.capture());

        CartItem cartItem = cartItemArgumentCaptor.getValue();

        assertThat(cartItem).isNotNull();
        assertThat(cartItem.getCart()).isEqualTo(cart);
        assertThat(cartItem.getPrice()).isEqualTo(productData.price());
        assertThat(cartItem.getQuantity()).isEqualTo(cartItemRequest.quantity());
        assertThat(cartItem.getProductId()).isEqualTo(productData.id());
        assertThat(cartItem.getProductName()).isEqualTo(productData.name());

        verify(productServiceClient, times(1)).retrieveProduct(1L);
        verify(cartRepository, times(1)).findByCustomerName("test@gmail.com");
        verify(cartItemRepository, times(1)).findByCartIdAndProductId(1L, 1L);
    }

    @Test
    void shouldThrowException_whenCartNotFound_onGetCart(){
        when(cartRepository.findByCustomerName("wrong@gmail.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cartService.getCart("wrong@gmail.com"));
    }

    @Test
    void shouldFindCart(){
        // Given
        Cart cart = Cart.builder()
                .id(1L)
                .customerName("test@gmail.com")
                .build();

        CartItem cartItem1 = CartItem.builder()
                .id(1L)
                .price(BigDecimal.valueOf(20))
                .productName("name1")
                .productId(1L)
                .quantity(1)
                .cart(cart)
                .build();

        CartItem cartItem2 = CartItem.builder()
                .id(2L)
                .price(BigDecimal.valueOf(20))
                .productName("name2")
                .productId(2L)
                .quantity(2)
                .cart(cart)
                .build();

        cart.setCartItems(List.of(cartItem1, cartItem2));

        when(cartRepository.findByCustomerName("test@gmail.com")).thenReturn(Optional.of(cart));

        // When
        CartResponse cartResponse = cartService.getCart("test@gmail.com");

        // Then
        assertThat(cartResponse).isNotNull();
        assertThat(cartResponse.customerName()).isEqualTo("test@gmail.com");
        assertThat(cartResponse.cartItems().size()).isEqualTo(2);
        assertThat(cartResponse.cartItems().get(0).productId()).isEqualTo(cartItem1.getProductId());
        assertThat(cartResponse.cartItems().get(0).productName()).isEqualTo(cartItem1.getProductName());
        assertThat(cartResponse.cartItems().get(0).price()).isEqualTo(cartItem1.getPrice());
        assertThat(cartResponse.cartItems().get(0).quantity()).isEqualTo(cartItem1.getQuantity());

        assertThat(cartResponse.cartItems().get(1).productId()).isEqualTo(cartItem2.getProductId());
        assertThat(cartResponse.cartItems().get(1).productName()).isEqualTo(cartItem2.getProductName());
        assertThat(cartResponse.cartItems().get(1).price()).isEqualTo(cartItem2.getPrice());
        assertThat(cartResponse.cartItems().get(1).quantity()).isEqualTo(cartItem2.getQuantity());
    }

    @Test
    void shouldThrowException_whenCartItemNotFound_onChangeQuantity(){
        CartItemChangeQuantityRequest dto = CartItemChangeQuantityRequest
                .builder()
                .cartItemId(1L)
                .quantity(2)
                .build();

        when(cartItemRepository.findByIdAndCartCustomerName(1L, "wrong@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cartService.changeQuantity(dto, "wrong@gmail.com"));
        verify(cartItemRepository, times(1)).findByIdAndCartCustomerName(1L, "wrong@gmail.com");
        verify(productServiceClient, never()).getQuantity(any());
    }

    @Test
    void shouldThrowException_whenProductOutOfStock_onChangeQuantity(){
        CartItemChangeQuantityRequest dto = CartItemChangeQuantityRequest
                .builder()
                .cartItemId(1L)
                .quantity(5)
                .build();

        CartItem cartItem = CartItem.builder()
                .id(1L)
                .price(BigDecimal.valueOf(20))
                .productName("name1")
                .productId(1L)
                .quantity(1)
                .build();

        when(cartItemRepository.findByIdAndCartCustomerName(1L, "test@gmail.com"))
                .thenReturn(Optional.of(cartItem));
        when(productServiceClient.getQuantity(1L)).thenReturn(4);

        assertThrows(ProductOutOfStockException.class,
                () -> cartService.changeQuantity(dto, "test@gmail.com"));
        verify(cartItemRepository, times(1)).findByIdAndCartCustomerName(1L, "test@gmail.com");
        verify(productServiceClient, times(1)).getQuantity(1L);
    }

    @Test
    void shouldChangeQuantity(){
        // Given
        CartItemChangeQuantityRequest dto = CartItemChangeQuantityRequest
                .builder()
                .cartItemId(1L)
                .quantity(2)
                .build();

        CartItem cartItem = CartItem.builder()
                .id(1L)
                .price(BigDecimal.valueOf(20))
                .productName("name1")
                .productId(1L)
                .quantity(1)
                .build();

        when(cartItemRepository.findByIdAndCartCustomerName(1L, "test@gmail.com"))
                .thenReturn(Optional.of(cartItem));
        when(productServiceClient.getQuantity(1L)).thenReturn(10);

        // When
        cartService.changeQuantity(dto, "test@gmail.com");

        // Then
        assertThat(cartItem.getQuantity()).isEqualTo(2);
        verify(cartItemRepository, times(1)).findByIdAndCartCustomerName(1L, "test@gmail.com");
        verify(productServiceClient, times(1)).getQuantity(1L);
    }

    @Test
    void shouldThrowException_whenCartNotFound_onClearCart(){
        when(cartRepository.findByCustomerName("wrong@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cartService.clearCart("wrong@gmail.com"));
        verify(cartItemRepository, never()).deleteAll(any());
    }

    @Test
    void shouldClearCart(){
        // Given
        Cart cart = Cart.builder()
                .id(1L)
                .customerName("test@gmail.com")
                .build();

        CartItem cartItem1 = CartItem.builder()
                .id(1L)
                .price(BigDecimal.valueOf(20))
                .productName("name1")
                .productId(1L)
                .quantity(1)
                .cart(cart)
                .build();

        CartItem cartItem2 = CartItem.builder()
                .id(2L)
                .price(BigDecimal.valueOf(10))
                .productName("name2")
                .productId(2L)
                .quantity(2)
                .cart(cart)
                .build();

        cart.setCartItems(new ArrayList<>(List.of(cartItem1, cartItem2)));

        when(cartRepository.findByCustomerName("test@gmail.com"))
                .thenReturn(Optional.of(cart));

        // When
        cartService.clearCart("test@gmail.com");

        // Then
        verify(cartItemRepository, never()).deleteAll(cart.getCartItems());
    }

    @Test
    void shouldThrowException_whenCartNotFound_onGetCartItems(){
        when(cartRepository.findByCustomerName("wrong@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cartService.getCartItems("wrong@gmail.com"));
        verify(cartRepository, times(1)).findByCustomerName("wrong@gmail.com");
    }

    @Test
    void shouldReturnCartItemResponse(){
        // Given
        Cart cart = Cart.builder()
                .id(1L)
                .customerName("test@gmail.com")
                .build();

        CartItem cartItem1 = CartItem.builder()
                .id(1L)
                .price(BigDecimal.valueOf(20))
                .productName("name1")
                .productId(1L)
                .quantity(1)
                .cart(cart)
                .build();

        CartItem cartItem2 = CartItem.builder()
                .id(2L)
                .price(BigDecimal.valueOf(10))
                .productName("name2")
                .productId(2L)
                .quantity(2)
                .cart(cart)
                .build();

        cart.setCartItems(List.of(cartItem1, cartItem2));

        when(cartRepository.findByCustomerName("test@gmail.com"))
                .thenReturn(Optional.of(cart));

        // When
        List<CartItemResponse> dtos = cartService.getCartItems("test@gmail.com");

        // Then
        assertThat(dtos.size()).isEqualTo(2);

        assertThat(dtos.get(0).id()).isEqualTo(cartItem1.getId());
        assertThat(dtos.get(0).quantity()).isEqualTo(cartItem1.getQuantity());
        assertThat(dtos.get(0).price()).isEqualTo(cartItem1.getPrice());
        assertThat(dtos.get(0).productName()).isEqualTo(cartItem1.getProductName());
        assertThat(dtos.get(0).productId()).isEqualTo(cartItem1.getProductId());

        assertThat(dtos.get(1).id()).isEqualTo(cartItem2.getId());
        assertThat(dtos.get(1).quantity()).isEqualTo(cartItem2.getQuantity());
        assertThat(dtos.get(1).price()).isEqualTo(cartItem2.getPrice());
        assertThat(dtos.get(1).productName()).isEqualTo(cartItem2.getProductName());
        assertThat(dtos.get(1).productId()).isEqualTo(cartItem2.getProductId());

        verify(cartRepository, times(1)).findByCustomerName("test@gmail.com");
    }
}
