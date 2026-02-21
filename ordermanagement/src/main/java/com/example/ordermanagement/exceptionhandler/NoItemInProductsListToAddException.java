package com.example.ordermanagement.exceptionhandler;

public class NoItemInProductsListToAddException extends RuntimeException {
    public NoItemInProductsListToAddException(String message) {
        super(message);
    }
}
