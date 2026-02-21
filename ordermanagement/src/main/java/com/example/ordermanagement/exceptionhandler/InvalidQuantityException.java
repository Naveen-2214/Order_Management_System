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
 * Exception thrown when a provided quantity value is invalid.
 *
 * <p>This exception typically indicates issues such as:
 * <ul>
 *     <li>Negative quantity values</li>
 *     <li>Zero quantity where positive value is required</li>
 *     <li>Quantity exceeding allowed limits</li>
 *     <li>Quantity not suitable for the requested operation</li>
 * </ul>
 *
 * <p>It extends {@link RuntimeException}, making it an unchecked exception.
 * The {@link GlobalExceptionHandler} captures this exception and converts it
 * into an HTTP 400 BAD REQUEST response with a descriptive error message.</p>
 */
public class InvalidQuantityException extends RuntimeException {
    /**
     * Creates a new InvalidQuantityException with the specified detail message.
     *
     * @param message detailed message explaining the invalid quantity condition
     */
    public InvalidQuantityException(String message) {
        super(message); // Pass the message to the RuntimeException constructor
    }
}
