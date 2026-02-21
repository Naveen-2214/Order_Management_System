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
 * Exception thrown when an invalid operation is attempted on an order
 * that has already been marked as delivered.
 *
 * <p>This exception is typically used to prevent:
 * <ul>
 *     <li>Re-delivering an already delivered order</li>
 *     <li>Cancelling or modifying a delivered order</li>
 *     <li>Any further state changes after the delivery stage</li>
 * </ul>
 *
 * <p>Since the class extends {@link RuntimeException}, it is unchecked and
 * can be thrown without explicit declaration. The {@link GlobalExceptionHandler}
 * catches this exception and returns an HTTP 400 BAD REQUEST with appropriate
 * error details.</p>
 */
public class OrderAlreadyDeliveredException extends RuntimeException {
    /**
     * Creates a new OrderAlreadyDeliveredException with the specified detail message.
     *
     * @param message explanation of why the attempted action is invalid for a delivered order
     */
    public OrderAlreadyDeliveredException(String message) {
        super(message);  // Pass the provided message to the parent RuntimeException
    }
}
