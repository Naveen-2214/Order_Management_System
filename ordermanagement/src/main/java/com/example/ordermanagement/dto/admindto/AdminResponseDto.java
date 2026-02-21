/** -----------------------------------------------------------------------------
 * Copyright (c) 2025 Phenom
 *  &copy; 2025 Online Grocery Delivery System
 *  All rights reserved.
 * This file is part of Online Grocery Delivery System
 * Unauthorized copying, modification, or distribution of this file,
 * via any medium is strictly prohibited.
 *  Author : Naveen
 *  Created on : 21.01.2026
 * -----------------------------------------------------------------------------*/

package com.example.ordermanagement.dto.admindto;

import com.example.ordermanagement.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) used to send admin details
 * back to the client.
 *
 * <p>This DTO represents admin information returned
 * after successful operations such as registration,
 * retrieval, or update.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminResponseDto {

    /**
     * MongoDB internal ID.
     */
    private String id;

    /**
     * Unique identifier of the admin.
     */
    private String adminId;

    /**
     * Full name of the admin.
     */
    private String name;

    /**
     * Email address of the admin.
     */
    private String email;

    /**
     * Phone number of the admin.
     */
    private String phoneNumber;

    /**
     * Residential address of the admin.
     */
    private String address;

    /**
     * Role of the admin.
     */
    private Role role;
}