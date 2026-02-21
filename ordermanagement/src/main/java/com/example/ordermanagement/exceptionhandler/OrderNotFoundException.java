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
 * Exception thrown when an order with the specified ID does not exist
 * or cannot be found in the system.
 *
 * <p>This exception is commonly used in scenarios such as:
 * <ul>
 *     <li>Fetching an order by ID that is not present in the database</li>
 *     <li>Updating or deleting a non-existing order</li>
 *     <li>Performing operations on an order reference that is invalid</li>
 * </ul>
 *
 * <p>The {@link GlobalExceptionHandler} captures this exception and returns
 * an HTTP 404 NOT FOUND response with a descriptive message.</p>
 *
 * <p>By extending {@link RuntimeException}, this is an unchecked exception,
 * allowing it to be thrown without explicit method declarations.</p>
 */
public class OrderNotFoundException extends RuntimeException {
    /**
     * Constructs a new OrderNotFoundException with the specified error message.
     *
     * @param message human-readable explanation of why the order was not found
     */
    public OrderNotFoundException(String message) {
        super(message);  // Pass the message to the parent RuntimeException constructor
    }
}
