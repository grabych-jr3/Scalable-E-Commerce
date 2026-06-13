package com.ogidazepam.order_service.controllers;

import com.ogidazepam.order_service.models.dtos.OrderResponse;
import com.ogidazepam.order_service.services.OrdersService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrdersService ordersService;

    @GetMapping()
    public ResponseEntity<List<OrderResponse>> findAllOrders(@AuthenticationPrincipal Jwt jwt){
        List<OrderResponse> orderResponses = ordersService.findAllOrders(jwt.getSubject());
        return new ResponseEntity<>(orderResponses, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> findOrder(@PathVariable Long id,
                                                   @AuthenticationPrincipal Jwt jwt){
        OrderResponse orderResponse = ordersService.findOrder(id, jwt.getSubject());
        return new ResponseEntity<>(orderResponse, HttpStatus.OK);
    }

    @PostMapping()
    public ResponseEntity<Void> createOrder(@AuthenticationPrincipal Jwt jwt){
        ordersService.createOrder(jwt.getSubject());
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

}
