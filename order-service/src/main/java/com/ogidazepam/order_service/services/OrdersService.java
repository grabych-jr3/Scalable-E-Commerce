package com.ogidazepam.order_service.services;

import com.ogidazepam.order_service.models.dtos.OrderItemResponse;
import com.ogidazepam.order_service.models.dtos.OrderResponse;

import java.util.List;

public interface OrdersService {
    List<OrderResponse> findAllOrders(String subject);
    OrderResponse findOrder(Long id, String subject);
    void createOrder(String subject);
    List<OrderItemResponse> getOrderItems(Long orderId);
    String getOrderStatus(Long orderId);
    void completeOrder(Long orderId);
    void failOrder(Long orderId);
}
