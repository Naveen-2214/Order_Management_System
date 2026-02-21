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
 * Exception thrown when a method argument is found to be invalid or unacceptable.
 *
 * <p>This custom exception extends {@link RuntimeException}, allowing it to be thrown
 * without being explicitly declared. It is typically used to signal that a client
 * has passed an incorrect or logically invalid argument to a controller or service method.</p>
 *
 * <p>The {@link GlobalExceptionHandler} class catches this exception and returns
 * a structured HTTP 400 BAD REQUEST response containing the error details.</p>
 */
public class InvalidArgumentException extends RuntimeException {
    /**
     * Constructs a new InvalidArgumentException with the specified detail message.
     *
     * @param message the human-readable message explaining the reason for the exception
     */
    public InvalidArgumentException(String message) {
        super(message); // Call parent class constructor to store message
    }
}
