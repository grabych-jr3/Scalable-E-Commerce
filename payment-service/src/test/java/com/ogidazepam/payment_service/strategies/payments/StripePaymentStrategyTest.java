package com.ogidazepam.payment_service.strategies.payments;

import com.ogidazepam.payment_service.feign.OrderServiceClient;
import com.ogidazepam.payment_service.feign.ProductServiceClient;
import com.ogidazepam.payment_service.models.dtos.OrderItemData;
import com.ogidazepam.payment_service.models.dtos.ProductData;
import com.ogidazepam.payment_service.models.entities.Payment;
import com.ogidazepam.payment_service.models.enums.PaymentStatus;
import com.ogidazepam.payment_service.repositories.PaymentRepository;
import com.ogidazepam.payment_service.services.StripeService;
import com.ogidazepam.payment_service.utils.OrderValidator;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
public class StripePaymentStrategyTest {

    @Mock
    private StripeService stripeService;

    @Mock
    private OrderValidator orderValidator;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private OrderServiceClient orderServiceClient;

    @Mock
    private ProductServiceClient productServiceClient;

    @InjectMocks
    private StripePaymentStrategy stripePaymentStrategy;

    @Captor
    private ArgumentCaptor<Payment> paymentArgumentCaptor;

    @Test
    void shouldCreateOrderAndReturnUrl() throws StripeException {
        String subject = "test@gmail.com";
        Long orderId = 1L;

        OrderItemData item = OrderItemData.builder()
                .quantity(2)
                .unitPrice(2000.0)
                .productId(1L)
                .productName("Laptop")
                .build();

        ProductData product = ProductData.builder()
                .id(1L)
                .price(2000.0)
                .name("Laptop")
                .quantity(5)
                .build();

        Session session = mock(Session.class);

        when(orderServiceClient.getOrderStatus(orderId))
                .thenReturn("PR");

        when(orderServiceClient.getOrderItems(orderId))
                .thenReturn(List.of(item));

        when(productServiceClient.getSpecifiedProducts(List.of(1L)))
                .thenReturn(List.of(product));

        when(session.getId()).thenReturn("session-id");
        when(session.getUrl()).thenReturn("https://stripe.com/pay");
        when(session.getCurrency()).thenReturn("pln");
        when(session.getAmountTotal()).thenReturn(400000L);

        when(stripeService.createSession(orderId, List.of(item)))
                .thenReturn(session);

        // When
        String result = stripePaymentStrategy.checkout(subject, orderId);

        assertThat(result).isEqualTo("https://stripe.com/pay");

        verify(orderValidator).validateNotCompleted("PR");

        verify(orderValidator).validateStock(
                anyList(),
                anyMap()
        );

        verify(stripeService)
                .createSession(orderId, List.of(item));

        verify(paymentRepository).save(paymentArgumentCaptor.capture());

        Payment payment = paymentArgumentCaptor.getValue();

        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.CREATED);
        assertThat(payment.getCheckoutId()).isEqualTo("session-id");
        assertThat(payment.getCurrency()).isEqualTo("pln");
        assertThat(payment.getTotalAmount()).isEqualTo(400000L);
        assertThat(payment.getOrderId()).isEqualTo(orderId);
        assertThat(payment.getCustomerName()).isEqualTo(subject);
    }
}
