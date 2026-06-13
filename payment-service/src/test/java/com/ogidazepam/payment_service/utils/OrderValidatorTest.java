package com.ogidazepam.payment_service.utils;

import com.ogidazepam.payment_service.exceptions.OrderAlreadyPaidException;
import com.ogidazepam.payment_service.exceptions.ProductOutOfStockException;
import com.ogidazepam.payment_service.models.dtos.OrderItemData;
import com.ogidazepam.payment_service.models.dtos.ProductData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
public class OrderValidatorTest {

    private OrderValidator orderValidator;

    @BeforeEach
    void setUp(){
        this.orderValidator = new OrderValidator();
    }

    @Test
    void shouldThrowException_whenStatusCompleted_onValidateNotCompleted(){
        String status = "CO";

        assertThatThrownBy(() -> orderValidator.validateNotCompleted(status))
                .isInstanceOf(OrderAlreadyPaidException.class)
                .hasMessage("Your order is already paid");
    }

    @Test
    void shouldThrowException_whenProductOutOfStock_onValidateStock(){
        // Given
        OrderItemData dto = OrderItemData.builder()
                .quantity(5)
                .unitPrice(100.0)
                .productName("name")
                .productId(1L)
                .build();

        ProductData productData = ProductData.builder()
                .id(1L)
                .name("name")
                .price(100.0)
                .quantity(4)
                .build();

        List<OrderItemData> items = List.of(dto);
        Map<Long, ProductData> map = Map.of(1L, productData);


        // When + Then
        assertThatThrownBy(() -> orderValidator.validateStock(items, map))
                .isInstanceOf(ProductOutOfStockException.class)
                .hasMessage("Not enough product quantity in the store");
    }

    @Test
    void shouldPassValidation_onValidateStock(){
        // Given
        OrderItemData dto = OrderItemData.builder()
                .quantity(4)
                .unitPrice(100.0)
                .productName("name")
                .productId(1L)
                .build();

        ProductData productData = ProductData.builder()
                .id(1L)
                .name("name")
                .price(100.0)
                .quantity(5)
                .build();

        List<OrderItemData> items = List.of(dto);
        Map<Long, ProductData> map = Map.of(1L, productData);


        // When + Then
        assertThatCode(() -> orderValidator.validateStock(items, map))
                .doesNotThrowAnyException();
    }
}
