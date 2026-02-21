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
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a shopping cart for a customer.
 *
 * <p>
 * Each customer has a single cart that stores selected products
 * before placing an order.
 *
 * <p>
 * The cart maintains:
 * <ul>
 *   <li>Customer identifier</li>
 *   <li>List of cart items</li>
 *   <li>Total price (including shipping if applicable)</li>
 *   <li>Soft delete flag</li>
 * </ul>
 *
 * <p>
 * Stored in MongoDB under the <b>cart</b> collection.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "cart")
public class Cart {

    /**
     * MongoDB internal document ID.
     */
    @Id
    private String id;

    /**
     * Unique identifier of the customer who owns this cart.
     */
    private String customerId;

    /**
     * List of items added to the cart.
     *
     * <p>
     * Initialized as an empty list to avoid NullPointerExceptions.
     */
    private List<CartItem> items = new ArrayList<>();

    /**
     * Total price of all cart items.
     *
     * <p>
     * This value is recalculated whenever items are added,
     * removed, or quantity is updated.
     */
    private BigDecimal totalPrice;

    /**
     * Soft delete flag.
     *
     * <p>
     * When set to true, the cart is considered inactive
     * but not physically removed from the database.
     */
    private boolean isDeleted = false;
}
