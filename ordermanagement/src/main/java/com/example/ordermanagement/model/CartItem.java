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

package com.example.ordermanagement.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Represents a single item inside a shopping cart.
 *
 * <p>
 * Each {@code CartItem} corresponds to one product selected by the customer
 * along with its quantity and price at the time of adding to cart.
 *
 * <p>
 * This class is embedded inside the {@link Cart} document
 * and is not stored as a separate MongoDB collection.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {

    /**
     * Unique identifier of the product.
     */
    private String productId;

    /**
     * Display name/title of the product.
     *
     * <p>
     * Stored to avoid extra product lookups while rendering cart UI.
     */
    private String title;

    /**
     * Price of the product at the time it was added to the cart.
     *
     * <p>
     * Using {@link BigDecimal} to maintain monetary precision.
     */
    private BigDecimal price;

    /**
     * Quantity of the product selected by the customer.
     */
    private Integer quantity;

    /**
     * Image URL of the product.
     *
     * <p>
     * Used directly by frontend for cart display.
     */
    private String imageUrl;
}
