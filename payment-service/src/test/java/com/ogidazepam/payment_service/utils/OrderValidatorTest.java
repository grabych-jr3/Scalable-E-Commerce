package com.ogidazepam.payment_service.utils;

import com.ogidazepam.payment_service.exceptions.FailedOrderException;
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
    void shouldThrowException_whenStatusFailed_onValidateNotCompleted(){
        String status = "FA";

        assertThatThrownBy(() -> orderValidator.validateNotCompleted(status))
                .isInstanceOf(FailedOrderException.class)
                .hasMessage("Failed order. Please create a new one");
    }
}
