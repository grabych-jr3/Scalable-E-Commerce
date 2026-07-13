package com.ogidazepam.payment_service.strategies.webhooks;

import com.ogidazepam.payment_service.services.StripeService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeError;
import com.stripe.model.checkout.Session;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
public class StripeWebhookHandlerTest {

    @Mock
    private StripeService stripeService;

    @Mock
    private PaymentCompletionService paymentCompletionService;

    @InjectMocks
    private StripeWebhookHandler stripeWebhookHandler;

    private String payload = "payload";
    private String signature = "signature";

    @Test
    void shouldHandleCompletedPayment() throws SignatureVerificationException {
        // Given
        Event event = mock(Event.class);
        Session session = mock(Session.class);

        when(stripeService.constructEvent(payload, signature))
                .thenReturn(event);
        when(event.getType()).thenReturn("checkout.session.completed");

        EventDataObjectDeserializer objectDeserializer = mock(EventDataObjectDeserializer.class);

        when(event.getDataObjectDeserializer())
                .thenReturn(objectDeserializer);
        when(objectDeserializer.getObject())
                .thenReturn(Optional.of(session));
        when(session.getId())
                .thenReturn("session-id");

        // When
        stripeWebhookHandler.handleWebhook(payload, signature);

        // Then
        verify(paymentCompletionService).handleSucceededEvent("session-id");
        verify(paymentCompletionService, never()).handleFailedEvent(anyLong());
        verify(paymentCompletionService, never()).handleExpirationEvent(anyString());
    }

    @Test
    void shouldHandleFailedPayment() throws SignatureVerificationException {
        // Given
        Event event = mock(Event.class);
        PaymentIntent paymentIntent = mock(PaymentIntent.class);

        when(stripeService.constructEvent(payload, signature))
                .thenReturn(event);
        when(event.getType()).thenReturn("payment_intent.payment_failed");

        EventDataObjectDeserializer objectDeserializer = mock(EventDataObjectDeserializer.class);

        when(event.getDataObjectDeserializer())
                .thenReturn(objectDeserializer);
        when(objectDeserializer.getObject())
                .thenReturn(Optional.of(paymentIntent));

        Map<String, String> map = Map.of("orderId", "1");

        when(paymentIntent.getMetadata())
                .thenReturn(map);

        StripeError error = mock(StripeError.class);

        when(paymentIntent.getLastPaymentError())
                .thenReturn(error);

        when(error.getMessage())
                .thenReturn("Card declined");

        // When
        stripeWebhookHandler.handleWebhook(payload, signature);

        // Then
        verify(paymentCompletionService)
                .handleFailedEvent(Long.parseLong(map.get("orderId")));
        verify(paymentCompletionService, never())
                .handleSucceededEvent(anyString());
        verify(paymentCompletionService, never())
                .handleExpirationEvent(anyString());

    }

    @Test
    void shouldHandleExpiredPayment() throws SignatureVerificationException {
        // Given
        Event event = mock(Event.class);
        Session session = mock(Session.class);

        when(stripeService.constructEvent(payload, signature))
                .thenReturn(event);

        when(event.getType())
                .thenReturn("checkout.session.expired");

        EventDataObjectDeserializer objectDeserializer = mock(EventDataObjectDeserializer.class);

        when(event.getDataObjectDeserializer())
                .thenReturn(objectDeserializer);
        when(objectDeserializer.getObject())
                .thenReturn(Optional.of(session));
        when(session.getId())
                .thenReturn("session-id");

        // When
        stripeWebhookHandler.handleWebhook(payload, signature);

        // Then
        verify(paymentCompletionService).handleExpirationEvent("session-id");
        verify(paymentCompletionService, never()).handleFailedEvent(anyLong());
        verify(paymentCompletionService, never()).handleSucceededEvent(anyString());
    }
}
