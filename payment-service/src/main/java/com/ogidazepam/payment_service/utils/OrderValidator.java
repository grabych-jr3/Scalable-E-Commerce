package com.ogidazepam.payment_service.utils;

import com.ogidazepam.payment_service.exceptions.FailedOrderException;
import com.ogidazepam.payment_service.exceptions.OrderAlreadyPaidException;
import com.ogidazepam.payment_service.exceptions.ProductOutOfStockException;
import com.ogidazepam.payment_service.models.dtos.OrderItemData;
import com.ogidazepam.payment_service.models.dtos.ProductData;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class OrderValidator {

    public void validateNotCompleted(String status){
        if(status.equals("CO")){
            throw new OrderAlreadyPaidException("Your order is already paid");
        }
        if (status.equals("FA")){
            throw new FailedOrderException("Failed order. Please create a new one");
        }
    }

    public void validateStock(List<OrderItemData> items, Map<Long, ProductData> productMap){
        for (OrderItemData orderItem : items){
            ProductData product = productMap.get(orderItem.productId());

            if (product.quantity() < orderItem.quantity()){
                throw new ProductOutOfStockException("Not enough product quantity in the store");
            }
        }
    }
}
