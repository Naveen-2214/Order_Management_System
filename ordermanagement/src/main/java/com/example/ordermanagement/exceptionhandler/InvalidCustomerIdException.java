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

/**
 * Exception thrown when a requested customer ID is invalid or does not exist in the system.
 *
 * <p>This exception extends {@link RuntimeException}, making it an unchecked exception.
 * It is typically used when:
 * <ul>
 *     <li>A customer ID is not found in the database</li>
 *     <li>A customer ID is malformed or logically incorrect</li>
 * </ul>
 *
 * <p>The {@link GlobalExceptionHandler} handles this exception and returns a structured
 * HTTP 400 BAD REQUEST response containing meaningful error details.</p>
 */
public class InvalidCustomerIdException extends RuntimeException {
    /**
     * Constructs a new InvalidCustomerIdException with the specified detail message.
     *
     * @param message the message describing why the customer ID is considered invalid
     */
    public InvalidCustomerIdException(String message) {
        super(message);  // Pass the message to the parent RuntimeException
    }
}
