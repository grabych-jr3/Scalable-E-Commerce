package com.ogidazepam.payment_service.strategies.payments;

import com.stripe.exception.StripeException;

public interface PaymentStrategy {
    String getProvider();
    String checkout(String subject, Long orderId) throws StripeException;
}
