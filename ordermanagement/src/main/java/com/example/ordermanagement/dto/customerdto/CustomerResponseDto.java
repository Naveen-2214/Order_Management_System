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

package com.example.ordermanagement.dto.customerdto;

import com.example.ordermanagement.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) used to send customer details
 * back to the client.
 *
 * <p>This DTO represents customer information returned
 * after successful operations such as registration,
 * retrieval, or update.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponseDto {

    /**
     * Unique identifier of the customer.
     */
    private String customerId;

    /**
     * Full name of the customer.
     */
    private String name;

    /**
     * Email address of the customer.
     */
    private String email;

    /**
     * Phone number of the customer.
     */
    private String phoneNumber;

    /**
     * Residential address of the customer.
     */
    private String address;

    /**
     * Encrypted or masked password of the customer.
     *
     * <p>Returned only if required by business logic.</p>
     */
    private String password;

    /**
     * Role of the customer.
     */
    private Role role;
}
