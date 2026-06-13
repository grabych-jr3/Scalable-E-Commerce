package com.ogidazepam.payment_service.strategies.webhooks;

import com.stripe.exception.SignatureVerificationException;

public interface PaymentWebhookHandler {
    String getProvider();
    void handleWebhook(String payload, String signature) throws SignatureVerificationException;
}
