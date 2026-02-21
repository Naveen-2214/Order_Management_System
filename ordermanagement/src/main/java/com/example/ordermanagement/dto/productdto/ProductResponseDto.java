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

package com.example.ordermanagement.dto.productdto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO used for sending product details in API responses.
 * <p>
 * Represents the product data returned to the client
 * after successful operations such as create, update, or fetch.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDto {

    /**
     * Unique identifier of the product.
     */
    private String productId;

    /**
     * Title or name of the product.
     */
    private String title;

    /**
     * Description of the product.
     */
    private String description;

    /**
     * Price of the product.
     */
    private BigDecimal price;

    /**
     * Category of the product.
     */
    private String category;

    /**
     * Image URL representing the product.
     */
    private String imageUrl;

    /**
     * Rating of the product.
     */
    private double rating;

    /**
     * Available quantity of the product.
     */
    private Integer quantity;
}
