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
 * Exception thrown when a requested product is not found in the system.
 *
 * <p>This exception is typically used in cases such as:
 * <ul>
 *     <li>Fetching product details by ID when the product does not exist</li>
 *     <li>Attempting to update or delete a non-existing product</li>
 *     <li>Order placement where a product referenced in the order is missing</li>
 * </ul>
 *
 * <p>The {@link GlobalExceptionHandler} handles this exception and returns
 * an HTTP 404 NOT FOUND response with a clear error message.</p>
 *
 * <p>Since this class extends {@link RuntimeException}, it is an unchecked exception,
 * allowing it to be thrown freely without explicit method signatures.</p>
 */
public class ProductNotFoundException extends RuntimeException {
    /**
     * Constructs a new ProductNotFoundException with the provided error message.
     *
     * @param message descriptive message indicating why the product was not found
     */
    public ProductNotFoundException(String message) {
        super(message);  // Pass the message to the parent RuntimeException
    }
}
