package com.ogidazepam.payment_service.services;

import com.ogidazepam.payment_service.strategies.payments.PaymentStrategy;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private final Map<String, PaymentStrategy> strategies;

    public PaymentService(@Value("${stripe.secret}") String stripeSecret, List<PaymentStrategy> strategyList){
        Stripe.apiKey = stripeSecret;
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(
                        PaymentStrategy::getProvider,
                        Function.identity()
                ));
    }

    public String checkout(String subject, String provider, Long orderId) throws StripeException {
        PaymentStrategy paymentStrategy = strategies.get(provider);

        if(paymentStrategy == null){
            throw new IllegalArgumentException("Unsupported provider");
        }

        return paymentStrategy.checkout(subject, orderId);
    }
}
