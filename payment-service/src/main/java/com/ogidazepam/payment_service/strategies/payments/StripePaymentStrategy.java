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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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
    public String checkout(String subject, Long orderId) throws StripeException {

        //* Check if order has already been completed
        String orderStatus = orderServiceClient.getOrderStatus(orderId);
        orderValidator.validateNotCompleted(orderStatus);

        //* If payment already exists, then change the status to EXPIRED
        markAsExpiredIfPaymentExists(orderId);

        List<OrderItemData> orderItemDataList = orderServiceClient.getOrderItems(orderId);

        //* Check for product's stock
        // 1. Get all productIds from OrderItems
        List<Long> productIds = orderItemDataList.stream()
                .map(OrderItemData::productId)
                .toList();

        // 2. Find all products by productIds and store them to the map
        Map<Long, ProductData> productDataMap = productServiceClient.getSpecifiedProducts(productIds)
                .stream()
                .collect(Collectors.toMap(ProductData::id, p -> p));

        // 3. Check if each product has enough items in stock
        orderValidator.validateStock(orderItemDataList, productDataMap);


        Session session = stripeService.createSession(orderId, orderItemDataList);

        Payment payment = Payment.builder()
                .paymentStatus(PaymentStatus.CREATED)
                .checkoutId(session.getId())
                .currency(session.getCurrency())
                .totalAmount(session.getAmountTotal())
                .orderId(orderId)
                .customerName(subject)
                .build();

        paymentRepository.save(payment);
        return session.getUrl();
    }

    private void markAsExpiredIfPaymentExists(long orderId){
        Optional<Payment> existing = paymentRepository.findFirstByOrderIdAndPaymentStatusOrderByCreatedAtDesc(orderId, PaymentStatus.CREATED);
        existing.ifPresent(p -> p.setPaymentStatus(PaymentStatus.EXPIRED));
    }
}