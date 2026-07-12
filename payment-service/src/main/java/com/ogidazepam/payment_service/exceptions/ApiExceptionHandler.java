package com.ogidazepam.payment_service.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ExceptionModel> illegalArgumentException(IllegalArgumentException e){
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ExceptionModel exceptionModel = buildExceptionModel(status, e.getMessage());
        return new ResponseEntity<>(exceptionModel, status);
    }

    @ExceptionHandler(ProductOutOfStockException.class)
    public ResponseEntity<ExceptionModel> productOutOfStockException(ProductOutOfStockException e){
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ExceptionModel exceptionModel = buildExceptionModel(status, e.getMessage());
        return new ResponseEntity<>(exceptionModel, status);
    }

    @ExceptionHandler(OrderAlreadyPaidException.class)
    public ResponseEntity<ExceptionModel> orderAlreadyPaidException(OrderAlreadyPaidException e){
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ExceptionModel exceptionModel = buildExceptionModel(status, e.getMessage());
        return new ResponseEntity<>(exceptionModel, status);
    }

    @ExceptionHandler(FailedOrderException.class)
    public ResponseEntity<ExceptionModel> failedOrderException(FailedOrderException e){
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ExceptionModel exceptionModel = buildExceptionModel(status, e.getMessage());
        return new ResponseEntity<>(exceptionModel, status);
    }

    private ExceptionModel buildExceptionModel(HttpStatus status, String message){
        return new ExceptionModel(
                message,
                Instant.now(),
                status
        );
    }
}
