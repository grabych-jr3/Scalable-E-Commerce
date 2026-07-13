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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {

    @Mock
    private OrdersRepository ordersRepository;

    @Mock
    private CartServiceClient cartServiceClient;

    @InjectMocks
    private OrdersServiceImpl orderService;

    @Captor
    private ArgumentCaptor<Orders> ordersArgumentCaptor;

    //* findAllOrders(String subject)
    @Test
    void shouldReturnOrderResponseList(){
        // Given
        Orders order1 = Orders.builder()
                .customerName("test@gmail.com")
                .totalAmount(BigDecimal.valueOf(1200))
                .orderStatus(OrderStatus.COMPLETED)
                .orderItems(List.of())
                .build();

        Orders order2 = Orders.builder()
                .customerName("test@gmail.com")
                .totalAmount(BigDecimal.valueOf(1600))
                .orderStatus(OrderStatus.FAILED)
                .orderItems(List.of())
                .build();

        when(ordersRepository.findAllByCustomerName("test@gmail.com"))
                .thenReturn(List.of(order1, order2));

        // When
        List<OrderResponse> dtos = orderService.findAllOrders("test@gmail.com");

        // Then
        assertThat(dtos.size()).isEqualTo(2);

        assertThat(dtos.get(0).orderStatus()).isEqualTo(order1.getOrderStatus());
        assertThat(dtos.get(0).totalAmount()).isEqualTo(order1.getTotalAmount());

        assertThat(dtos.get(1).orderStatus()).isEqualTo(order2.getOrderStatus());
        assertThat(dtos.get(1).totalAmount()).isEqualTo(order2.getTotalAmount());
    }

    //* findOrder(Long id, String subject)
    @Test
    void shouldThrowException_whenOrderNotFound_onFindOrder(){
        when(ordersRepository.findByIdAndCustomerName(1L, "wrong@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.findOrder(1L, "wrong@gmail.com"));
    }

    @Test
    void shouldReturnOrderResponse_onFindOrder(){
        // Given
        Orders order1 = Orders.builder()
                .customerName("test@gmail.com")
                .totalAmount(BigDecimal.valueOf(1200))
                .orderStatus(OrderStatus.COMPLETED)
                .orderItems(List.of())
                .build();

        when(ordersRepository.findByIdAndCustomerName(1L, "test@gmail.com"))
                .thenReturn(Optional.of(order1));

        // When
        OrderResponse orderResponse = orderService.findOrder(1L, "test@gmail.com");

        // Then
        assertThat(orderResponse).isNotNull();
        assertThat(orderResponse.orderStatus()).isEqualTo(order1.getOrderStatus());
        assertThat(orderResponse.totalAmount()).isEqualTo(order1.getTotalAmount());
    }

    //* createOrder(subject)
    @Test
    void shouldThrowException_whenCartIsEmpty_onCreateOrder(){
        when(cartServiceClient.getCartItems("test@gmail.com"))
                .thenReturn(List.of());

        assertThrows(CartIsEmptyException.class,
                () -> orderService.createOrder("test@gmail.com"));
        verify(ordersRepository, never()).save(any());
    }

    @Test
    void shouldCreateOrderWithCorrectTotalAmount(){
        // Given
        CartItemData dto1 = CartItemData.builder()
                .productId(1L)
                .productName("name1")
                .price(BigDecimal.valueOf(20))
                .quantity(1)
                .build();

        CartItemData dto2 = CartItemData.builder()
                .productId(2L)
                .productName("name2")
                .price(BigDecimal.valueOf(10))
                .quantity(2)
                .build();

        when(cartServiceClient.getCartItems("test@gmail.com"))
                .thenReturn(List.of(dto1, dto2));

        // When
        orderService.createOrder("test@gmail.com");

        // Then
        verify(ordersRepository, times(1)).save(ordersArgumentCaptor.capture());

        Orders order = ordersArgumentCaptor.getValue();

        assertThat(order.getCustomerName()).isEqualTo("test@gmail.com");
        BigDecimal expected = dto1.price()
                .multiply(BigDecimal.valueOf(dto1.quantity()))
                        .add(dto2.price().multiply(BigDecimal.valueOf(dto2.quantity())));
        assertThat(order.getTotalAmount()).isEqualByComparingTo(expected);
    }

    //* getOrderItems(Long orderId)
    @Test
    void shouldReturnOrderItemResponseList(){
        // Given
        Orders order = Orders.builder()
                .customerName("test@gmail.com")
                .orderStatus(OrderStatus.PROCESSING)
                .totalAmount(BigDecimal.valueOf(1500))
                .build();

        OrderItem item1 = OrderItem.builder()
                .productName("name1")
                .productId(1L)
                .unitPrice(BigDecimal.valueOf(700))
                .quantity(1)
                .order(order)
                .build();

        OrderItem item2 = OrderItem.builder()
                .productName("name2")
                .productId(2L)
                .unitPrice(BigDecimal.valueOf(800))
                .quantity(1)
                .order(order)
                .build();

        order.setOrderItems(List.of(item1, item2));

        when(ordersRepository.findById(1L)).thenReturn(Optional.of(order));

        // When
        List<OrderItemResponse> dtos = orderService.getOrderItems(1L);

        // Then
        assertThat(dtos.size()).isEqualTo(2);

        assertThat(dtos.get(0).productName()).isEqualTo(item1.getProductName());
        assertThat(dtos.get(0).unitPrice()).isEqualTo(item1.getUnitPrice());
        assertThat(dtos.get(0).productName()).isEqualTo(item1.getProductName());
        assertThat(dtos.get(0).productId()).isEqualTo(item1.getProductId());

        assertThat(dtos.get(1).productName()).isEqualTo(item2.getProductName());
        assertThat(dtos.get(1).unitPrice()).isEqualTo(item2.getUnitPrice());
        assertThat(dtos.get(1).productName()).isEqualTo(item2.getProductName());
        assertThat(dtos.get(1).productId()).isEqualTo(item2.getProductId());
    }

    @Test
    void shouldThrowException_whenOrderNotFound_onGetOrderItems(){
        when(ordersRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.getOrderItems(1L));
    }

    //* getOrderStatus(Long orderId)
    @Test
    void shouldThrowException_whenOrderNotFound_onGetOrderStatus(){
        when(ordersRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.getOrderStatus(1L));
    }

    @Test
    void shouldReturnOrderStatus(){
        // Given
        Orders order = Orders.builder()
                .customerName("test@gmail.com")
                .orderStatus(OrderStatus.PROCESSING)
                .totalAmount(BigDecimal.valueOf(1500))
                .build();

        when(ordersRepository.findById(1L)).thenReturn(Optional.of(order));

        // When
        String orderStatus = orderService.getOrderStatus(1L);

        // Then
        assertThat(orderStatus).isEqualTo("PR");
    }

    //* completeOrder(Long orderId)
    @Test
    void shouldThrowException_whenOrderNotFound_onCompleteOrder(){
        when(ordersRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.completeOrder(1L));
    }

    @Test
    void shouldCompleteOrder(){
        // Given
        Orders order = Orders.builder()
                .customerName("test@gmail.com")
                .orderStatus(OrderStatus.PROCESSING)
                .totalAmount(BigDecimal.valueOf(1500))
                .build();

        when(ordersRepository.findById(1L)).thenReturn(Optional.of(order));

        // When
        orderService.completeOrder(1L);

        // Then
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.COMPLETED);
    }

    //* shouldFailOrder(Long orderId)
    @Test
    void shouldFailOrder(){
        // Given
        Orders order = Orders.builder()
                .customerName("test@gmail.com")
                .orderStatus(OrderStatus.PROCESSING)
                .totalAmount(BigDecimal.valueOf(1500))
                .build();

        when(ordersRepository.findById(1L))
                .thenReturn(Optional.of(order));

        // When
        orderService.failOrder(1L);

        // Then
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.FAILED);
    }

    @Test
    void shouldThrowException_whenOrderNotFound_onFailOrder(){
        // Given
        when(ordersRepository.findById(anyLong()))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> orderService.failOrder(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Order not found");
    }
}