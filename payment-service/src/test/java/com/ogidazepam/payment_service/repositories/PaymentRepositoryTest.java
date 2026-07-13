package com.ogidazepam.payment_service.repositories;

import com.ogidazepam.payment_service.models.entities.Payment;
import com.ogidazepam.payment_service.models.enums.PaymentStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class PaymentRepositoryTest {

    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    void shouldReturnFirstPaymentByOrderIdAndPaymentStatusOrderByCreatedAtDesc(){
        Payment payment1 = Payment.builder()
                .orderId(1L)
                .customerName("test1@gmail.com")
                .paymentStatus(PaymentStatus.CREATED)
                .checkoutId("session1")
                .currency("pln")
                .totalAmount(BigDecimal.valueOf(3650))
                .build();

        Payment payment2 = Payment.builder()
                .orderId(1L)
                .customerName("test1@gmail.com")
                .paymentStatus(PaymentStatus.CREATED)
                .checkoutId("session2")
                .currency("pln")
                .totalAmount(BigDecimal.valueOf(3650))
                .build();

        Payment payment3 = Payment.builder()
                .orderId(2L)
                .customerName("test1@gmail.com")
                .paymentStatus(PaymentStatus.CREATED)
                .checkoutId("session3")
                .currency("pln")
                .totalAmount(BigDecimal.valueOf(3650))
                .build();

        paymentRepository.save(payment1);
        paymentRepository.save(payment2);
        paymentRepository.save(payment3);

        Payment payment = paymentRepository.findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(1L, PaymentStatus.CREATED).get();

        assertThat(payment).isNotNull();
        assertThat(payment.getOrderId()).isEqualTo(payment2.getOrderId());
        assertThat(payment.getPaymentStatus()).isEqualTo(payment2.getPaymentStatus());
        assertThat(payment.getCustomerName()).isEqualTo(payment2.getCustomerName());
        assertThat(payment.getOrderId()).isEqualTo(payment2.getOrderId());
        assertThat(payment.getCheckoutId()).isEqualTo(payment2.getCheckoutId());
    }

    @Test
    void shouldReturnPaymentByCheckoutId(){
        Payment payment1 = Payment.builder()
                .orderId(1L)
                .customerName("test1@gmail.com")
                .paymentStatus(PaymentStatus.CREATED)
                .checkoutId("session1")
                .currency("pln")
                .totalAmount(BigDecimal.valueOf(3650))
                .build();

        Payment payment2 = Payment.builder()
                .orderId(1L)
                .customerName("test1@gmail.com")
                .paymentStatus(PaymentStatus.CREATED)
                .checkoutId("session2")
                .currency("pln")
                .totalAmount(BigDecimal.valueOf(3650))
                .build();

        paymentRepository.save(payment1);
        paymentRepository.save(payment2);

        Payment payment = paymentRepository.findByCheckoutId("session2").get();

        assertThat(payment).isNotNull();
        assertThat(payment.getOrderId()).isEqualTo(payment2.getOrderId());
        assertThat(payment.getPaymentStatus()).isEqualTo(payment2.getPaymentStatus());
        assertThat(payment.getCustomerName()).isEqualTo(payment2.getCustomerName());
        assertThat(payment.getOrderId()).isEqualTo(payment2.getOrderId());
        assertThat(payment.getCheckoutId()).isEqualTo(payment2.getCheckoutId());
    }
}
