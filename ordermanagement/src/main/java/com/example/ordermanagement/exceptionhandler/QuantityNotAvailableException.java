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
 * Exception thrown when the requested product quantity is not available.
 *
 * <p>This exception typically indicates scenarios such as:</p>
 * <ul>
 *     <li>User requests more quantity than available stock</li>
 *     <li>Product stock becomes zero or insufficient during order placement</li>
 *     <li>Inventory constraints blocking the requested operation</li>
 * </ul>
 *
 * <p>The {@link GlobalExceptionHandler} captures this exception and returns
 * an HTTP 400 BAD REQUEST response, including a meaningful error message.</p>
 *
 * <p>This class extends {@link RuntimeException}, making it an unchecked exception
 * that does not require explicit declaration in method signatures.</p>
 */
public class QuantityNotAvailableException extends RuntimeException {
    /**
     * Constructs a new QuantityNotAvailableException with the specified detail message.
     *
     * @param message a descriptive explanation of why the quantity request could not be fulfilled
     */
    public QuantityNotAvailableException(String message) {
        super(message);  // Pass message to the RuntimeException constructor
    }
}
