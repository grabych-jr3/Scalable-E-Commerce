package com.ogidazepam.payment_service.services;

import com.ogidazepam.payment_service.strategies.webhooks.PaymentWebhookHandler;
import com.stripe.exception.SignatureVerificationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
public class WebhookServiceTest {

    @Mock
    private PaymentWebhookHandler webhookHandler;

    private WebhookService webhookService;

    @BeforeEach
    void setUp(){
        when(webhookHandler.getProvider()).thenReturn("stripe");

        webhookService = new WebhookService(List.of(webhookHandler));
    }

    @Test
    void shouldThrowException_whenProviderIsNotSupported() throws SignatureVerificationException {
        assertThatThrownBy(() -> webhookService.handleWebhook(
                "wrong",
                "payload",
                "signature"
        ))
                .isInstanceOf(IllegalArgumentException.class);

        verify(webhookHandler, never())
                .handleWebhook("payload", "signature");
    }
}
