package com.ogidazepam.payment_service.services;

import com.ogidazepam.payment_service.strategies.payments.PaymentStrategy;
import com.stripe.exception.StripeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class PaymentServiceTest {

    @Mock
    private PaymentStrategy stripeStrategy;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        when(stripeStrategy.getProvider()).thenReturn("stripe");

        paymentService = new PaymentService(
                "test-secret",
                List.of(stripeStrategy)
        );
    }

    @Test
    void shouldCheckoutUsingSpecifiedProvider() throws StripeException {
        // Given
        String expectedUrl = "https://stripe.com/checkout";

        when(stripeStrategy.checkout(
                "test@gmail.com",
                1L
        )).thenReturn(expectedUrl);

        // When
        String result = paymentService.checkout(
                "test@gmail.com",
                "stripe",
                1L
        );

        // Then
        assertThat(result).isEqualTo(expectedUrl);

        verify(stripeStrategy, times(1))
                .checkout("test@gmail.com", 1L);
    }

    @Test
    void shouldThrowExceptionWhenProviderIsUnsupported() throws StripeException {
        // When + Then
        assertThatThrownBy(() ->
                paymentService.checkout(
                        "test@gmail.com",
                        "paypal",
                        1L
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Unsupported provider");

        verify(stripeStrategy, never())
                .checkout(anyString(), anyLong());
    }
}
