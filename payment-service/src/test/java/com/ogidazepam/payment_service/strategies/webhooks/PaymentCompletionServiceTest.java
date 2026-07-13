package com.ogidazepam.payment_service.strategies.webhooks;

import com.ogidazepam.payment_service.exceptions.ResourceNotFoundException;
import com.ogidazepam.payment_service.feign.CartServiceClient;
import com.ogidazepam.payment_service.feign.OrderServiceClient;
import com.ogidazepam.payment_service.feign.ProductServiceClient;
import com.ogidazepam.payment_service.models.entities.Payment;
import com.ogidazepam.payment_service.models.enums.PaymentStatus;
import com.ogidazepam.payment_service.repositories.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
public class PaymentCompletionServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private OrderServiceClient orderServiceClient;

    @Mock
    private ProductServiceClient productServiceClient;

    @Mock
    private CartServiceClient cartServiceClient;

    @InjectMocks
    private PaymentCompletionService paymentCompletionService;

    //* handleSucceededEvent(String sessionId)
    @Test
    void shouldThrowException_whenPaymentNotFound_onHandleSucceededEvent(){
        when(paymentRepository.findByCheckoutId("session-id"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentCompletionService
                .handleSucceededEvent("session-id"))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(orderServiceClient, never()).completeOrder(anyLong());
        verify(productServiceClient, never()).reduceQuantity(anyMap());
    }

    @Test
    void shouldCompletePaymentAndReduceProductQuantity(){
        // Given
        Payment payment = Payment.builder()
                .id(1L)
                .orderId(1L)
                .checkoutId("session-id")
                .paymentStatus(PaymentStatus.CREATED)
                .totalAmount(BigDecimal.valueOf(4000))
                .customerName("test@gmail.com")
                .build();

        when(paymentRepository.findByCheckoutId("session-id"))
                .thenReturn(Optional.of(payment));

        // When
        paymentCompletionService.handleSucceededEvent("session-id");

        // Then
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.SUCCESS);

        verify(orderServiceClient).completeOrder(payment.getOrderId());
        verify(cartServiceClient).clearCart(payment.getCustomerName());
        verify(productServiceClient).confirmSelling(payment.getOrderId());
    }

    //* handleFailedEvent(Long orderId)
    @Test
    void shouldThrowException_whenPaymentNotFound_onHandleFailedEvent(){
        when(paymentRepository.findByCheckoutId("session-id"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentCompletionService
                .handleSucceededEvent("session-id"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldFailPayment(){
        // Given
        Payment payment = Payment.builder()
                .id(1L)
                .orderId(1L)
                .checkoutId("session-id")
                .paymentStatus(PaymentStatus.CREATED)
                .totalAmount(BigDecimal.valueOf(4000))
                .customerName("test@gmail.com")
                .build();

        when(paymentRepository.findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(payment.getOrderId(), PaymentStatus.CREATED))
                .thenReturn(Optional.of(payment));

        // When
        paymentCompletionService.handleFailedEvent(payment.getOrderId());

        // Then
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.FAILED);
    }

    //* handleExpirationEvent(String sessionId)
    @Test
    void shouldExpirePayment(){
        // Given
        Payment payment = Payment.builder()
                .id(1L)
                .orderId(1L)
                .checkoutId("session-id")
                .paymentStatus(PaymentStatus.CREATED)
                .totalAmount(BigDecimal.valueOf(4000))
                .customerName("test@gmail.com")
                .build();

        when(paymentRepository.findByCheckoutId(payment.getCheckoutId()))
                .thenReturn(Optional.of(payment));

        // When
        paymentCompletionService.handleExpirationEvent(payment.getCheckoutId());

        // Then
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.EXPIRED);

        verify(orderServiceClient, times(1)).failOrder(anyLong());
        verify(cartServiceClient, times(1)).clearCart(anyString());
    }

    @Test
    void shouldThrowException_whenPaymentNotFound_onHandleExpirationEvent(){
        when(paymentRepository.findByCheckoutId("session-id"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentCompletionService.handleExpirationEvent("session-id"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Payment not found");

        verify(orderServiceClient, never()).failOrder(anyLong());
        verify(cartServiceClient, never()).clearCart(anyString());
    }
}
