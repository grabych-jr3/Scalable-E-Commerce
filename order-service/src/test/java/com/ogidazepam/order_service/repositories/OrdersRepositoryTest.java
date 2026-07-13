package com.ogidazepam.order_service.repositories;

import com.ogidazepam.order_service.models.entities.Orders;
import com.ogidazepam.order_service.models.enums.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class OrdersRepositoryTest {

    @Autowired
    private OrdersRepository ordersRepository;

    @Test
    void shouldReturnAllOrdersByCustomerName(){
        Orders order1 = Orders.builder()
                .customerName("test1@gmail.com")
                .totalAmount(BigDecimal.valueOf(3650))
                .orderStatus(OrderStatus.COMPLETED)
                .build();

        Orders order2 = Orders.builder()
                .customerName("test2@gmail.com")
                .totalAmount(BigDecimal.valueOf(2750))
                .orderStatus(OrderStatus.FAILED)
                .build();

        ordersRepository.save(order1);
        ordersRepository.save(order2);

        List<Orders> orders = ordersRepository.findAllByCustomerName("test1@gmail.com");

        assertThat(orders.size()).isEqualTo(1);
        assertThat(orders.getFirst().getCustomerName()).isEqualTo(order1.getCustomerName());
        assertThat(orders.getFirst().getOrderStatus()).isEqualTo(order1.getOrderStatus());
        assertThat(orders.getFirst().getTotalAmount()).isEqualTo(order1.getTotalAmount());
    }

    @Test
    void shouldReturnOrderByIdAndCustomerName(){
        Orders order1 = Orders.builder()
                .customerName("test1@gmail.com")
                .totalAmount(BigDecimal.valueOf(3650))
                .orderStatus(OrderStatus.COMPLETED)
                .build();

        ordersRepository.save(order1);

        Orders order = ordersRepository.findByIdAndCustomerName(order1.getId(), "test1@gmail.com").get();

        assertThat(order).isNotNull();
        assertThat(order.getCustomerName()).isEqualTo(order1.getCustomerName());
        assertThat(order.getOrderStatus()).isEqualTo(order1.getOrderStatus());
        assertThat(order.getTotalAmount()).isEqualTo(order1.getTotalAmount());
    }
}
