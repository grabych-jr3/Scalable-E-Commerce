package com.ogidazepam.payment_service.utils;

import com.ogidazepam.payment_service.exceptions.ResourceNotFoundException;
import com.ogidazepam.payment_service.feign.OrderServiceClient;
import com.ogidazepam.payment_service.feign.ProductServiceClient;
import com.ogidazepam.payment_service.models.entities.Payment;
import com.ogidazepam.payment_service.models.enums.PaymentStatus;
import com.ogidazepam.payment_service.repositories.PaymentRepository;
import com.ogidazepam.payment_service.strategies.webhooks.PaymentCompletionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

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

    @InjectMocks
    private PaymentCompletionService paymentCompletionService;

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
                .totalAmount(40000L)
                .customerName("test@gmail.com")
                .build();

        when(paymentRepository.findByCheckoutId("session-id"))
                .thenReturn(Optional.of(payment));

        when(orderServiceClient.getOrderItems(payment.getOrderId()))
                .thenReturn(List.of());

        // When
        paymentCompletionService.handleSucceededEvent("session-id");

        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.SUCCESS);

        verify(orderServiceClient).completeOrder(payment.getOrderId());
        verify(orderServiceClient).getOrderItems(payment.getOrderId());
        verify(productServiceClient).reduceQuantity(anyMap());
    }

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
                .totalAmount(40000L)
                .customerName("test@gmail.com")
                .build();

        when(paymentRepository.findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(payment.getOrderId(), PaymentStatus.CREATED))
                .thenReturn(Optional.of(payment));

        // When
        paymentCompletionService.handleFailedEvent(payment.getOrderId());

        // Then
        assertThat(payment.getPaymentStatus()).isEqualTo(PaymentStatus.FAILED);
    }
}
