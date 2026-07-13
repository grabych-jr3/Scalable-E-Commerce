package com.ogidazepam.payment_service.strategies.payments;

import com.ogidazepam.payment_service.feign.OrderServiceClient;
import com.ogidazepam.payment_service.feign.ProductServiceClient;
import com.ogidazepam.payment_service.models.dtos.OrderItemData;
import com.ogidazepam.payment_service.models.dtos.ProductData;
import com.ogidazepam.payment_service.models.dtos.ProductReserveRequest;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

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
    void shouldCreateCheckoutSessionAndSavePayment() throws StripeException {
        // Given
        String subject = "test@gmail.com";
        Long orderId = 1L;

        OrderItemData item = OrderItemData.builder()
                .productId(10L)
                .productName("Laptop")
                .quantity(2)
                .unitPrice(BigDecimal.valueOf(2000))
                .build();

        Session session = mock(Session.class);

        when(orderServiceClient.getOrderStatus(orderId))
                .thenReturn("PR");

        when(orderServiceClient.getOrderItems(orderId))
                .thenReturn(List.of(item));

        when(paymentRepository.findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(
                orderId,
                PaymentStatus.CREATED))
                .thenReturn(Optional.empty());

        when(stripeService.createSession(orderId, List.of(item)))
                .thenReturn(session);

        when(session.getId()).thenReturn("session-id");
        when(session.getUrl()).thenReturn("https://stripe.com/pay");
        when(session.getCurrency()).thenReturn("pln");
        when(session.getAmountTotal()).thenReturn(4000L);

        // When
        String url = stripePaymentStrategy.checkout(subject, orderId);

        // Then
        assertThat(url).isEqualTo("https://stripe.com/pay");

        verify(orderValidator).validateNotCompleted("PR");

        verify(productServiceClient).reserve(List.of(
                new ProductReserveRequest(orderId, 10L, 2)
        ));

        verify(stripeService).createSession(orderId, List.of(item));

        verify(paymentRepository).save(paymentArgumentCaptor.capture());

        Payment payment = paymentArgumentCaptor.getValue();

        assertThat(payment.getCheckoutId()).isEqualTo("session-id");
        assertThat(payment.getCurrency()).isEqualTo("pln");
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.CREATED);
        assertThat(payment.getCustomerName()).isEqualTo(subject);
        assertThat(payment.getOrderId()).isEqualTo(orderId);
        assertThat(payment.getTotalAmount())
                .isEqualByComparingTo(BigDecimal.valueOf(40));
    }

    @Test
    void shouldExpirePreviousPayment() throws StripeException {

        Long orderId = 1L;

        Payment existing = Payment.builder()
                .paymentStatus(PaymentStatus.CREATED)
                .build();

        OrderItemData item = OrderItemData.builder()
                .productId(1L)
                .quantity(1)
                .unitPrice(BigDecimal.TEN)
                .build();

        Session session = mock(Session.class);

        when(orderServiceClient.getOrderStatus(orderId))
                .thenReturn("PR");

        when(orderServiceClient.getOrderItems(orderId))
                .thenReturn(List.of(item));

        when(paymentRepository.findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(
                orderId,
                PaymentStatus.CREATED))
                .thenReturn(Optional.of(existing));

        when(stripeService.createSession(orderId, List.of(item)))
                .thenReturn(session);

        when(session.getId()).thenReturn("id");
        when(session.getUrl()).thenReturn("url");
        when(session.getCurrency()).thenReturn("pln");
        when(session.getAmountTotal()).thenReturn(1000L);

        // When
        stripePaymentStrategy.checkout("user", orderId);

        // Then
        assertThat(existing.getPaymentStatus())
                .isEqualTo(PaymentStatus.EXPIRED);
    }

    @Test
    void shouldReserveProductsBeforeCreatingSession() throws StripeException {

        Long orderId = 5L;

        OrderItemData item1 = OrderItemData.builder()
                .productId(1L)
                .quantity(2)
                .unitPrice(BigDecimal.ONE)
                .build();

        OrderItemData item2 = OrderItemData.builder()
                .productId(2L)
                .quantity(5)
                .unitPrice(BigDecimal.ONE)
                .build();

        Session session = mock(Session.class);

        when(orderServiceClient.getOrderStatus(orderId))
                .thenReturn("PR");

        when(orderServiceClient.getOrderItems(orderId))
                .thenReturn(List.of(item1, item2));

        when(paymentRepository.findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(
                orderId,
                PaymentStatus.CREATED))
                .thenReturn(Optional.empty());

        when(stripeService.createSession(orderId, List.of(item1, item2)))
                .thenReturn(session);

        when(session.getId()).thenReturn("id");
        when(session.getUrl()).thenReturn("url");
        when(session.getCurrency()).thenReturn("pln");
        when(session.getAmountTotal()).thenReturn(100L);

        // When
        stripePaymentStrategy.checkout("user", orderId);

        // Then
        ArgumentCaptor<List<ProductReserveRequest>> captor =
                ArgumentCaptor.forClass(List.class);

        verify(productServiceClient).reserve(captor.capture());

        List<ProductReserveRequest> requests = captor.getValue();

        assertThat(requests).containsExactly(
                new ProductReserveRequest(orderId, 1L, 2),
                new ProductReserveRequest(orderId, 2L, 5)
        );
    }
}
