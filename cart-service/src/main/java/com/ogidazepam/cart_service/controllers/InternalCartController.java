package com.ogidazepam.cart_service.controllers;

import com.ogidazepam.cart_service.models.dtos.CartItemResponse;
import com.ogidazepam.cart_service.services.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/internal/carts")
@RequiredArgsConstructor
public class InternalCartController {

    private final CartService cartService;

    @PostMapping("/create-cart")
    public ResponseEntity<Void> createCart(@RequestParam String username){
        cartService.createCart(username);
        return new ResponseEntity(HttpStatus.CREATED);
    }

    @GetMapping("/get-cart-items")
    public ResponseEntity<List<CartItemResponse>> getCartItems(@RequestParam String username){
        List<CartItemResponse> dtos = cartService.getCartItems(username);
        return new ResponseEntity<>(dtos, HttpStatus.OK);
    }

    @DeleteMapping("/clear-cart")
    public ResponseEntity<Void> clearCart(@RequestParam String username){
        cartService.clearCart(username);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

