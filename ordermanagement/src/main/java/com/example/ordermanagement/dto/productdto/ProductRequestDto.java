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

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO used for creating a new product.
 * <p>
 * Contains all mandatory fields required to add a product
 * along with validation constraints to ensure data integrity.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequestDto {

    /**
     * Title or name of the product.
     * Cannot be null or blank.
     */
    @NotBlank(message = "Name is required")
    private String title;

    /**
     * Detailed description of the product.
     * Cannot be null or blank.
     */
    @NotBlank(message = "Description is required")
    private String description;

    /**
     * Price of the product.
     * Must be greater than 0 with a maximum of 10 integer digits
     * and 2 decimal places.
     */
    @NotNull(message = "price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Max 10 digits and 2 decimal places allowed")
    private BigDecimal price;

    /**
     * Category under which the product is listed.
     * Cannot be null or blank.
     */
    @NotBlank(message = "Category is required")
    private String category;

    /**
     * URL of the product image.
     * Cannot be null or blank.
     */
    @NotBlank(message = "Image Url is required")
    private String imageUrl;

    /**
     * Product rating.
     * Must be between 0 and 5 (inclusive).
     */
    @NotNull(message = "Rating is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Rating cannot be less than 0")
    @DecimalMax(value = "5.0", inclusive = true, message = "Rating cannot exceed 5")
    private Double rating;

    /**
     * Available quantity of the product in stock.
     * Must be zero or greater.
     */
    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity must be greater than zero")
    private Integer quantity;
}
