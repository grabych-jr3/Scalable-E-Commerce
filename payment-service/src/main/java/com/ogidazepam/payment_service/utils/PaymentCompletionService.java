package com.ogidazepam.payment_service.utils;

import com.ogidazepam.payment_service.exceptions.ResourceNotFoundException;
import com.ogidazepam.payment_service.feign.OrderServiceClient;
import com.ogidazepam.payment_service.feign.ProductServiceClient;
import com.ogidazepam.payment_service.models.dtos.OrderItemData;
import com.ogidazepam.payment_service.models.entities.Payment;
import com.ogidazepam.payment_service.models.enums.PaymentStatus;
import com.ogidazepam.payment_service.repositories.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentCompletionService {

    private final PaymentRepository paymentRepository;
    private final OrderServiceClient orderServiceClient;
    private final ProductServiceClient productServiceClient;

    @Transactional
    public void handleSucceededEvent(String sessionId){
        Payment payment = paymentRepository.findByCheckoutId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        orderServiceClient.completeOrder(payment.getOrderId());


        // Reduce products' quantity
        Map<Long, Integer> productMap = orderServiceClient.getOrderItems(payment.getOrderId())
                .stream()
                .collect(Collectors.toMap(OrderItemData::productId, OrderItemData::quantity));

        productServiceClient.reduceQuantity(productMap);
    }

    @Transactional
    public void handleFailedEvent(Long orderId){
        Payment payment = paymentRepository.findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(orderId, PaymentStatus.CREATED)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        payment.setPaymentStatus(PaymentStatus.FAILED);
    }
}
