package com.ogidazepam.payment_service.services;

import com.ogidazepam.payment_service.strategies.webhooks.PaymentWebhookHandler;
import com.stripe.exception.SignatureVerificationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WebhookService {

    private final Map<String, PaymentWebhookHandler> handlers;

    public WebhookService(List<PaymentWebhookHandler> handlerList){
        this.handlers = handlerList.stream()
                .collect(Collectors.toMap(
                        PaymentWebhookHandler::getProvider,
                        Function.identity()
                ));
    }

    public void handleWebhook(String provider, String payload, String signature) throws SignatureVerificationException {
        PaymentWebhookHandler handler = handlers.get(provider);

        if (handler == null){
            throw new IllegalArgumentException("Unsupported provider");
        }

        handler.handleWebhook(payload, signature);
    }
}
