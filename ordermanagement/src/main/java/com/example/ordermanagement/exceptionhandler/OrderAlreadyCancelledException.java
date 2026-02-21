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
 * Exception thrown when an operation is attempted on an order
 * that has already been cancelled.
 *
 * <p>This exception is commonly used to prevent:
 * <ul>
 *     <li>Re-cancelling an already cancelled order</li>
 *     <li>Updating or shipping a cancelled order</li>
 *     <li>Performing invalid state transitions on orders</li>
 * </ul>
 *
 * <p>It extends {@link RuntimeException}, allowing it to be thrown without
 * explicit declaration. The {@link GlobalExceptionHandler} catches this
 * exception and returns an HTTP 400 BAD REQUEST with a meaningful message.</p>
 */
public class OrderAlreadyCancelledException extends RuntimeException {
    /**
     * Constructs a new OrderAlreadyCancelledException with the specified detail message.
     *
     * @param message explanation of why the operation is invalid for a cancelled order
     */
    public OrderAlreadyCancelledException(String message) {
        super(message);  // Pass the message to the parent RuntimeException
    }
}
