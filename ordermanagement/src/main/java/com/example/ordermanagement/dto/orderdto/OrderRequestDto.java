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

package com.example.ordermanagement.dto.orderdto;

import com.example.ordermanagement.model.CartItem;
import com.example.ordermanagement.model.enums.PaymentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequestDto {

    /**
     * Unique identifier of the customer placing the order.
     *
     * <p>Must not be null or empty; validated by {@link NotBlank}.</p>
     */
    @NotBlank(message = "customerId is required")
    private String customerId;

    /**
     * Full name of the customer.
     *
     * <p>Used for shipping, billing, and display purposes.</p>
     * <p>Must not be blank.</p>
     */

    private String customerName;
    /**
     * List of items included in the order.
     *
     * <p>This list cannot be empty — at least one item is required to place an order.
     * The {@link CartItem} model contains product ID, quantity, and pricing details.</p>
     */
    @NotEmpty(message = "Order must contain at least one Item")
    private List<CartItem> items;


    private String customerAddress;

    private String customerPhone;
    /**
     * Indicates the payment method used for the order.
     *
     * <p>Example values: COD, ONLINE</p>
     * <p>Validation is optional; default handling depends on service logic.</p>
     */
    private PaymentType paymentType;
}
