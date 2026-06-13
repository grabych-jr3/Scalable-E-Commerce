package com.ogidazepam.payment_service.repositories;

import com.ogidazepam.payment_service.models.entities.Payment;
import com.ogidazepam.payment_service.models.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(long orderId, PaymentStatus paymentStatus);
    Optional<Payment> findByCheckoutId(String checkoutId);
}
