package com.ogidazepam.payment_service.strategies.webhooks;

import com.ogidazepam.payment_service.exceptions.ResourceNotFoundException;
import com.ogidazepam.payment_service.feign.CartServiceClient;
import com.ogidazepam.payment_service.feign.OrderServiceClient;
import com.ogidazepam.payment_service.feign.ProductServiceClient;
import com.ogidazepam.payment_service.models.entities.Payment;
import com.ogidazepam.payment_service.models.enums.PaymentStatus;
import com.ogidazepam.payment_service.repositories.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentCompletionService {

    private final PaymentRepository paymentRepository;
    private final OrderServiceClient orderServiceClient;
    private final ProductServiceClient productServiceClient;
    private final CartServiceClient cartServiceClient;

    @Transactional
    public void handleSucceededEvent(String sessionId){
        Payment payment = paymentRepository.findByCheckoutId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        orderServiceClient.completeOrder(payment.getOrderId());

        cartServiceClient.clearCart(payment.getCustomerName());
        productServiceClient.confirmSelling(payment.getOrderId());
    }

    @Transactional
    public void handleFailedEvent(Long orderId){
        Payment payment = paymentRepository.findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(orderId, PaymentStatus.CREATED)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        payment.setPaymentStatus(PaymentStatus.FAILED);
    }

    @Transactional
    public void handleExpirationEvent(String sessionId) {
        Payment payment = paymentRepository.findByCheckoutId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        payment.setPaymentStatus(PaymentStatus.EXPIRED);
        orderServiceClient.failOrder(payment.getOrderId());
        cartServiceClient.clearCart(payment.getCustomerName());
    }
}
