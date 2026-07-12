package com.ogidazepam.product_service.controllers;

import com.ogidazepam.product_service.models.dtos.ProductReserveRequest;
import com.ogidazepam.product_service.models.dtos.ProductResponse;
import com.ogidazepam.product_service.services.InventoryReservationService;
import com.ogidazepam.product_service.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/internal/products")
@RequiredArgsConstructor
public class ProductInternalController {

    private final ProductService productService;
    private final InventoryReservationService inventoryReservationService;

    @GetMapping("/{id}/get-quantity")
    public ResponseEntity<Integer> getQuantity(@PathVariable Long id){
        int quantity = productService.getQuantity(id);
        return new ResponseEntity<>(quantity, HttpStatus.OK);
    }

    @GetMapping("/get-specified-products")
    public ResponseEntity<List<ProductResponse>> getSpecifiedProducts(@RequestParam List<Long> ids){
        List<ProductResponse> productResponses = productService.findSpecifiedProducts(ids);
        return new ResponseEntity<>(productResponses, HttpStatus.OK);
    }

    @PostMapping("/reduce-quantity")
    public ResponseEntity<Void> reduceQuantity(@RequestBody Map<Long, Integer> productMap){
        productService.reduceQuantity(productMap);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/reserve")
    public ResponseEntity<Void> reserveProduct(@RequestBody List<ProductReserveRequest> requests){
        productService.reserveProduct(requests);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/confirm-selling")
    public ResponseEntity<Void> confirmSelling(@RequestParam Long orderId){
        inventoryReservationService.confirmSelling(orderId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
