package com.ogidazepam.user_service.exceptions;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ExceptionModel> badCredentialsException(BadCredentialsException e){
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        ExceptionModel exceptionModel = buildExceptionModel(status, e.getMessage());
        return new ResponseEntity<>(exceptionModel, status);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ExceptionModel> dataIntegrityViolationException(
            DataIntegrityViolationException e) {

        HttpStatus status = HttpStatus.CONFLICT;

        ExceptionModel exceptionModel = buildExceptionModel(
                status,
                e.getMessage()
        );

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

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ExceptionModel> emailAlreadyExistsException(EmailAlreadyExistsException e){
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ExceptionModel exceptionModel = buildExceptionModel(status, e.getMessage());
        return new ResponseEntity<>(exceptionModel, status);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ExceptionModel> usernameNotFoundException(UsernameNotFoundException e){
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
