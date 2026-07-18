package com.ogidazepam.order_service.services;

import com.ogidazepam.order_service.exceptions.CartIsEmptyException;
import com.ogidazepam.order_service.exceptions.ResourceNotFoundException;
import com.ogidazepam.order_service.feign.CartServiceClient;
import com.ogidazepam.order_service.models.dtos.CartItemData;
import com.ogidazepam.order_service.models.dtos.OrderItemResponse;
import com.ogidazepam.order_service.models.dtos.OrderResponse;
import com.ogidazepam.order_service.models.entities.OrderItem;
import com.ogidazepam.order_service.models.entities.Orders;
import com.ogidazepam.order_service.models.enums.OrderStatus;
import com.ogidazepam.order_service.repositories.OrdersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrdersServiceImpl implements OrdersService{

    private final OrdersRepository ordersRepository;
    private final CartServiceClient cartServiceClient;

    @Override
    public List<OrderResponse> findAllOrders(String subject) {
        List<Orders> orders =
                ordersRepository.findAllByCustomerName(subject);

        return orders.stream()
                .map(this::toOrderResponse)
                .toList();
    }

    @Override
    public OrderResponse findOrder(Long id, String subject) {
        Orders order = ordersRepository.findByIdAndCustomerName(id, subject)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        return toOrderResponse(order);
    }

    @Override
    @Transactional
    public void createOrder(String subject) {
        List<CartItemData> cartItemDataList = cartServiceClient.getCartItems(subject);
        if (cartItemDataList.isEmpty()){
            log.warn("User {} failed to create order: cart is empty", subject);
            throw new CartIsEmptyException("Cart is empty");
        }

        Orders order = Orders.builder()
                .customerName(subject)
                .orderStatus(OrderStatus.PROCESSING)
                .build();

        List<OrderItem> orderItems = cartItemDataList.stream()
                .map(c -> OrderItem.builder()
                        .quantity(c.quantity())
                        .productId(c.productId())
                        .unitPrice(c.price())
                        .productName(c.productName())
                        .order(order)
                        .build()
                )
                .toList();

        order.setOrderItems(orderItems);

        BigDecimal total_amount = countTotalAmount(orderItems);

        order.setTotalAmount(total_amount);

        ordersRepository.save(order);
        log.info("User {} created order {}", subject, order.getId());
    }

    @Override
    public List<OrderItemResponse> getOrderItems(Long orderId) {
        Orders orders = ordersRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        return orders.getOrderItems().stream()
                .map(this::toOrderItemResponse)
                .toList();
    }

    @Override
    public String getOrderStatus(Long orderId) {
        Orders orders = ordersRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        return orders.getOrderStatus().getCode();
    }

    @Override
    @Transactional
    public void completeOrder(Long orderId){
        Orders orders = ordersRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        orders.setOrderStatus(OrderStatus.COMPLETED);
        log.info("Order {} was completed", orderId);
    }

    @Override
    @Transactional
    public void failOrder(Long orderId) {
        Orders orders = ordersRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        orders.setOrderStatus(OrderStatus.FAILED);
        log.info("Order {} was failed", orderId);
    }

    private BigDecimal countTotalAmount(List<OrderItem> orderItems){
        BigDecimal total_amount = BigDecimal.ZERO;

        for(OrderItem orderItem : orderItems){
            total_amount = total_amount.add(
                    orderItem.getUnitPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()))
            );
        }

        return total_amount;
    }

    private OrderResponse toOrderResponse(Orders order) {

        List<OrderItemResponse> orderItems =
                order.getOrderItems().stream()
                        .map(this::toOrderItemResponse)
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getOrderStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                orderItems
        );
    }

    private OrderItemResponse toOrderItemResponse(OrderItem orderItem) {

        return new OrderItemResponse(
                orderItem.getId(),
                orderItem.getUnitPrice(),
                orderItem.getQuantity(),
                orderItem.getProductId(),
                orderItem.getProductName()
        );
    }
}
