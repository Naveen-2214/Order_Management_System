/** -----------------------------------------------------------------------------
 * Copyright (c) 2025 Phenom
 *  &copy; 2025 Online Grocery Delivery System
 *  All rights reserved.
 * This file is part of Online Grocery Delivery System
 * Unauthorized copying, modification, or distribution of this file,
 * via any medium is strictly prohibited.
 *  Author : Naveen
 *  Created on : 05.12.2025
 * -----------------------------------------------------------------------------*/

package com.example.ordermanagement.exceptionhandler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getAllErrors()
                .forEach(error -> {
                    String fieldName = ((FieldError) error).getField();
                    String errorMessage = error.getDefaultMessage();
                    errors.put(fieldName, errorMessage);
                });

        Map<String, Object> response = errorStructure(errors, "Validation Failed", HttpStatus.BAD_REQUEST);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AgentNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleAgentNotFoundException(AgentNotFoundException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.NOT_FOUND);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleCustomerNotFoundException(CustomerNotFoundException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.NOT_FOUND);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(DeliveryBoyNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleDeliveryBoyNotFoundException(DeliveryBoyNotFoundException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.NOT_FOUND);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidArgumentException(InvalidArgumentException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidCustomerIdException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCustomerIdException(InvalidCustomerIdException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidQuantityException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidQuantityException(InvalidQuantityException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NoItemInProductsListToAddException.class)
    public ResponseEntity<Map<String, Object>> handleNoItemInProductsListToAddException(NoItemInProductsListToAddException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(OrderAlreadyCancelledException.class)
    public ResponseEntity<Map<String, Object>> handleOrderAlreadyCancelledException(OrderAlreadyCancelledException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(OrderAlreadyDeliveredException.class)
    public ResponseEntity<Map<String, Object>> handleOrderAlreadyDeliveredException(OrderAlreadyDeliveredException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleOrderNotFoundException(OrderNotFoundException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.NOT_FOUND);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductNotFoundException(ProductNotFoundException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.NOT_FOUND);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(QuantityNotAvailableException.class)
    public ResponseEntity<Map<String, Object>> handleQuantityNotAvailableException(QuantityNotAvailableException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> response = errorStructure(ex.getClass().getSimpleName(), ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public Map<String, Object> errorStructure(Object error, String message, HttpStatus status) {
        Map<String, Object> res = new HashMap<>();
        res.put("error", error);
        res.put("timestamp", LocalDateTime.now().toString());
        res.put("message", message);
        res.put("status", status.value());
        return res;
    }
}
