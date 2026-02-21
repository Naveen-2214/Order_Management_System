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

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) used to receive cart-related requests
 * from the client.
 *
 * <p>This DTO contains the product identifier and the quantity
 * that a customer wants to add to the cart.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartRequestDto {

    /**
     * Unique identifier of the product to be added to the cart.
     *
     * <p>This field must not be blank.</p>
     */
    @NotBlank(message = "productId is required")
    private String productId;

    /**
     * Quantity of the product requested by the customer.
     *
     * <p>This field must not be null and should be greater than zero.</p>
     */
    @NotNull(message = "quantity must be greater than 1")
    private Integer quantity;
}
