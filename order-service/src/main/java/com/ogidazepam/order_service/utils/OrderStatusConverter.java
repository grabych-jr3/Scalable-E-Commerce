package com.ogidazepam.order_service.utils;

import com.ogidazepam.order_service.models.enums.OrderStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class OrderStatusConverter implements AttributeConverter<OrderStatus, String> {
    @Override
    public String convertToDatabaseColumn(OrderStatus orderStatus) {
        return orderStatus != null ? orderStatus.getCode() : null;
    }

    @Override
    public OrderStatus convertToEntityAttribute(String s) {
        return s != null ? OrderStatus.formCode(s) : null;
    }
}
