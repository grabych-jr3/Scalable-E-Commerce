package com.ogidazepam.payment_service.controllers;

import com.ogidazepam.payment_service.services.PaymentService;
import com.stripe.exception.StripeException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<String> checkout(@AuthenticationPrincipal Jwt jwt,
                                           @RequestParam Long orderId,
                                           @RequestParam String provider) throws StripeException {
        String paymentUrl = paymentService.checkout(jwt.getSubject(), provider, orderId);
        return new ResponseEntity<>(paymentUrl, HttpStatus.CREATED);
    }
}
