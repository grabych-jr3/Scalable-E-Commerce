package com.ogidazepam.order_service.controllers;

import com.ogidazepam.order_service.models.dtos.OrderItemResponse;
import com.ogidazepam.order_service.services.OrdersService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/internal/orders")
@RequiredArgsConstructor
public class InternalOrderController {

    private final OrdersService ordersService;

    @GetMapping("/get-order-items")
    public ResponseEntity<List<OrderItemResponse>> getOrderItems(@RequestParam Long orderId){
        List<OrderItemResponse> orderItemResponses = ordersService.getOrderItems(orderId);
        return new ResponseEntity<>(orderItemResponses, HttpStatus.OK);
    }

    @GetMapping("/get-status")
    public ResponseEntity<String> getOrderStatus(@RequestParam Long orderId){
        String status = ordersService.getOrderStatus(orderId);
        return new ResponseEntity<>(status, HttpStatus.OK);
    }

    @PostMapping("/complete-order")
    public ResponseEntity<Void> completeOrder(@RequestParam Long orderId){
        ordersService.completeOrder(orderId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/fail-order")
    public ResponseEntity<Void> failOrder(@RequestParam Long orderId){
        ordersService.failOrder(orderId);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
