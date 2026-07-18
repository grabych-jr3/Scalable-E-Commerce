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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StripePaymentStrategy implements PaymentStrategy{

    private final StripeService stripeService;
    private final OrderValidator orderValidator;
    private final PaymentRepository paymentRepository;
    private final OrderServiceClient orderServiceClient;
    private final ProductServiceClient productServiceClient;

    @Override
    public String getProvider() {
        return "stripe";
    }

    @Override
    @Transactional
    public String checkout(String subject, Long orderId) throws StripeException {

        //* Check if order has already been completed
        String orderStatus = orderServiceClient.getOrderStatus(orderId);
        orderValidator.validateNotCompleted(orderStatus);

        //* If payment already exists, then change the status to EXPIRED
        markAsExpiredIfPaymentExists(orderId);

        List<OrderItemData> orderItemDataList = orderServiceClient.getOrderItems(orderId);

        //* Reserve products
        List<ProductReserveRequest> requests = orderItemDataList.stream()
                .map(o -> new ProductReserveRequest(
                        orderId,
                        o.productId(),
                        o.quantity()
                ))
                .toList();

        productServiceClient.reserve(requests);

        //* Create session
        Session session = stripeService.createSession(orderId, orderItemDataList);

        Payment payment = Payment.builder()
                .paymentStatus(PaymentStatus.CREATED)
                .checkoutId(session.getId())
                .currency(session.getCurrency())
                .totalAmount(BigDecimal.valueOf(session.getAmountTotal()).movePointLeft(2))
                .orderId(orderId)
                .customerName(subject)
                .build();

        paymentRepository.save(payment);
        log.info(
                "User {} created Payment {} with checkoutSession {} for Order {}",
                subject,
                payment.getId(),
                payment.getCheckoutId(),
                payment.getOrderId()
        );
        return session.getUrl();
    }

    private void markAsExpiredIfPaymentExists(long orderId){
        Optional<Payment> existing = paymentRepository.findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(orderId, PaymentStatus.CREATED);
        existing.ifPresent(p -> p.setPaymentStatus(PaymentStatus.EXPIRED));
    }
}