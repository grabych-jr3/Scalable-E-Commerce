package com.ogidazepam.payment_service.controllers;

import com.ogidazepam.payment_service.services.WebhookService;
import com.stripe.exception.SignatureVerificationException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments/webhooks")
@RequiredArgsConstructor
public class PaymentWebhookController {

    private final WebhookService webhookService;

    @PostMapping("/stripe")
    public void stripeWebhook(@RequestBody String payload,
                              @RequestHeader("Stripe-Signature") String header) throws SignatureVerificationException {
        webhookService.handleWebhook("stripe", payload, header);
    }
}
