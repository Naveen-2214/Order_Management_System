package com.example.ordermanagement.exceptionhandler;

public class DeliveryBoyNotFoundException extends RuntimeException {
    public DeliveryBoyNotFoundException(String message) {
        super(message);
    }
}
