package com.ogidazepam.payment_service.exceptions;

public class FailedOrderException extends RuntimeException {
    public FailedOrderException(String message) {
        super(message);
    }
}
