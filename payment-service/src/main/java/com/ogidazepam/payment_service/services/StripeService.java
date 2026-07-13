package com.ogidazepam.payment_service.services;

import com.ogidazepam.payment_service.models.dtos.OrderItemData;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StripeService {

    @Value("${stripe.webhook.signing.secret}")
    private String signingSecret;

    private SessionCreateParams createSessionCreateParams(long orderId, List<SessionCreateParams.LineItem> lineItems){
        return SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("http://localhost:8080/success")
                .setCancelUrl("http://localhost:8080/cancel")
                .setExpiresAt(
                        Instant.now().plus(30, ChronoUnit.MINUTES).getEpochSecond()
                )
                .putMetadata("orderId", String.valueOf(orderId))
                .setPaymentIntentData(
                        SessionCreateParams.PaymentIntentData.builder()
                                .putMetadata("orderId", String.valueOf(orderId))
                                .build()
                )
                .addAllLineItem(lineItems)
                .build();
    }

    private SessionCreateParams.LineItem mapToLineItem(OrderItemData item) {
        return SessionCreateParams.LineItem.builder()
                .setQuantity((long) item.quantity())
                .setPriceData(
                        SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("pln")
                                .setUnitAmount(item.unitPrice().multiply(BigDecimal.valueOf(100)).longValueExact())
                                .setProductData(
                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                .setName(item.productName())
                                                .build()
                                )
                                .build()
                )
                .build();
    }

    public Session createSession(Long id, List<OrderItemData> orderItemDataList) throws StripeException {
        List<SessionCreateParams.LineItem> lineItems = orderItemDataList
                .stream()
                .map(this::mapToLineItem)
                .toList();

        SessionCreateParams params = createSessionCreateParams(id, lineItems);

        return Session.create(params);
    }

    public Event constructEvent(String payload, String header) throws SignatureVerificationException {
        return Webhook.constructEvent(payload, header, signingSecret);
    }

}