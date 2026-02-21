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

package com.example.ordermanagement.dto.cartdto;

import com.example.ordermanagement.model.CartItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Data Transfer Object (DTO) used to send cart details
 * back to the client.
 *
 * <p>This DTO represents the current state of a customer's cart,
 * including total price and list of cart items.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartResponseDto {

    /**
     * Unique identifier of the customer who owns the cart.
     */
    private String customerId;

    /**
     * Total price of all items present in the cart.
     */
    private BigDecimal totalPrice;

    /**
     * List of items currently added to the cart.
     */
    private List<CartItem> items;
}
