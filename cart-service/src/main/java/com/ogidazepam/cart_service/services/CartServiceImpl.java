package com.ogidazepam.cart_service.services;

import com.ogidazepam.cart_service.exceptions.ProductOutOfStockException;
import com.ogidazepam.cart_service.exceptions.ResourceNotFoundException;
import com.ogidazepam.cart_service.feign.ProductServiceClient;
import com.ogidazepam.cart_service.models.dtos.*;
import com.ogidazepam.cart_service.models.entities.Cart;
import com.ogidazepam.cart_service.models.entities.CartItem;
import com.ogidazepam.cart_service.repositories.CartItemRepository;
import com.ogidazepam.cart_service.repositories.CartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService{

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductServiceClient productServiceClient;

    @Override
    public void createCart(String username) {
        Cart cart = Cart.builder().customerName(username).build();
        cartRepository.save(cart);
        log.info("Cart {} was created for user {}", cart.getId(), username);
    }

    @Override
    @Transactional
    public void addToCart(CartItemRequest dto, String subject){
        ProductData productData = productServiceClient.retrieveProduct(dto.productId());

        if(productData.quantity() < dto.quantity()){
            log.warn(
                    "User {} failed to add Product {} (quantity {}) to cart: insufficient stock",
                    subject,
                    productData.id(),
                    dto.quantity()
            );
            throw new ProductOutOfStockException("Not enough items in store");
        }

        Cart cart = cartRepository.findByCustomerName(subject)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        Optional<CartItem> existingCartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productData.id());

        if(existingCartItem.isPresent()){
            CartItem cartItem = existingCartItem.get();
            if((cartItem.getQuantity() + dto.quantity()) > productData.quantity()){
                log.warn(
                        "User {} failed to add Product {} (quantity {}) to cart: insufficient stock",
                        subject,
                        productData.id(),
                        dto.quantity()
                );
                throw new ProductOutOfStockException("Not enough items in store");
            }
            cartItem.setQuantity(cartItem.getQuantity() + dto.quantity());
        }else{
            CartItem cartItem = CartItem.builder()
                    .cart(cart)
                    .price(productData.price())
                    .quantity(dto.quantity())
                    .productId(dto.productId())
                    .productName(productData.name())
                    .build();

            cartItemRepository.save(cartItem);
        }
        log.info(
                "User {} added Product {} (quantity {}) to cart",
                subject,
                productData.id(),
                dto.quantity()
        );
    }

    @Override
    public CartResponse getCart(String subject){
        Cart cart = cartRepository.findByCustomerName(subject)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        List<CartItemResponse> dtos = cart.getCartItems().stream()
                .map(this::toCartItemResponse)
                .toList();

        return new CartResponse(
                cart.getId(),
                cart.getCustomerName(),
                dtos
        );
    }

    @Override
    @Transactional
    public void changeQuantity(CartItemChangeQuantityRequest dto, String subject){
        CartItem cartItem = cartItemRepository.findByIdAndCartCustomerName(dto.cartItemId(), subject)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem not found"));

        int productQuantity = productServiceClient.getQuantity(cartItem.getProductId());
        if(productQuantity < dto.quantity()){
            log.warn(
                    "User {} failed to change quantity of cart item {}: insufficient stock",
                    subject,
                    cartItem.getId()
            );
            throw new ProductOutOfStockException("Not enough items in store");
        }

        cartItem.setQuantity(dto.quantity());
        log.info(
                "User {} changed quantity of cart item {} to {}",
                subject,
                cartItem.getId(),
                dto.quantity()
        );
    }

    @Override
    @Transactional
    public void clearCart(String subject){
        Cart cart = cartRepository.findByCustomerName(subject)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        cart.getCartItems().clear();
        log.info("User {} cleared cart {}", subject, cart.getId());
    }

    @Override
    public List<CartItemResponse> getCartItems(String subject){
        Cart cart = cartRepository.findByCustomerName(subject)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        return cart.getCartItems().stream().map(this::toCartItemResponse).toList();
    }

    private CartItemResponse toCartItemResponse(CartItem cartItem){
        return new CartItemResponse(
                cartItem.getId(),
                cartItem.getPrice(),
                cartItem.getQuantity(),
                cartItem.getProductId(),
                cartItem.getProductName()
        );
    }
}
