package com.ogidazepam.cart_service.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ExceptionModel> resourceNotFoundException(ResourceNotFoundException e){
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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> methodArgumentNotValidException(MethodArgumentNotValidException e){
        Map<String, String> errors = new HashMap<>();

        e.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        ));

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    private ExceptionModel buildExceptionModel(HttpStatus status, String message){
        return new ExceptionModel(
                message,
                Instant.now(),
                status
        );
    }
}
