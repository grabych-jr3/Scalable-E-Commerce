package com.ogidazepam.cart_service.controllers;

import com.ogidazepam.cart_service.models.dtos.CartItemChangeQuantityRequest;
import com.ogidazepam.cart_service.models.dtos.CartItemRequest;
import com.ogidazepam.cart_service.models.dtos.CartResponse;
import com.ogidazepam.cart_service.services.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/get-cart")
    public ResponseEntity<CartResponse> getCart(@AuthenticationPrincipal Jwt jwt) {
        CartResponse dto = cartService.getCart(jwt.getSubject());
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    @PostMapping("/add-to-cart")
    public ResponseEntity<Void> addToCart(@RequestBody @Valid CartItemRequest dto,
                                          @AuthenticationPrincipal Jwt jwt) {
        cartService.addToCart(dto, jwt.getSubject());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PatchMapping("/change-quantity")
    public ResponseEntity<Void> changeQuantity(@RequestBody @Valid CartItemChangeQuantityRequest dto,
                                               @AuthenticationPrincipal Jwt jwt) {
        cartService.changeQuantity(dto, jwt.getSubject());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @DeleteMapping("/clear-cart")
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal Jwt jwt){
        cartService.clearCart(jwt.getSubject());
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}