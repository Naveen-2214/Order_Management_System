/** -----------------------------------------------------------------------------
 * Copyright (c) 2025 Phenom
 *  &copy; 2025 Online Grocery Delivery System
 *  All rights reserved.
 *  This file is part of Online Grocery Delivery System
 *  Unauthorized copying, modification, or distribution of this file,
 *  via any medium is strictly prohibited.
 *  Author : Naveen
 *  Created on : 05.12.2025
 * -----------------------------------------------------------------------------*/

package com.example.ordermanagement.dto.customerdto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;

/**
 * Data Transfer Object (DTO) used to capture customer
 * registration or creation requests.
 *
 * <p>This DTO validates customer input such as name,
 * email, phone number, address, and password.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequestDto {

    /**
     * Full name of the customer.
     */
    @NotBlank(message = "Name is required")
    private String name;

    /**
     * Email address of the customer.
     *
     * <p>This field must be unique and follow a valid email format.</p>
     */
    @NotBlank(message = "Email is required")
    @Indexed(unique = true)
    @Pattern(
            regexp = "^[a-zA-Z0-9.]+@[a-zA-Z]+\\.com$",
            message = "Invalid Email"
    )
    private String email;

    /**
     * Phone number of the customer.
     *
     * <p>This field must be unique and contain exactly 10 digits,
     * starting with digits between 6 and 9.</p>
     */
    @NotBlank(message = "Phone Number is required")
    @Indexed(unique = true)
    @Pattern(
            regexp = "^[6-9]\\d{9}$",
            message = "Phone Number must be 10 digits"
    )
    private String phoneNumber;

    /**
     * Residential address of the customer.
     */
    @NotBlank(message = "Address is required")
    private String address;

    /**
     * Password used for customer authentication.
     */
    @NotBlank(message = "Password required")
    private String password;
}
