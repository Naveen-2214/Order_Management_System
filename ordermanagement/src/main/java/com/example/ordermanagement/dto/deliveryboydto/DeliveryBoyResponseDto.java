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

package com.example.ordermanagement.dto.deliveryboydto;

import com.example.ordermanagement.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) used to send
 * delivery agent details to the client.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryBoyResponseDto {

    /**
     * Unique identifier of the delivery agent.
     */
    private String deliveryBoyId;

    /**
     * Name of the delivery agent.
     */
    private String name;

    /**
     * Email address of the delivery agent.
     */
    private String email;

    /**
     * Phone number of the delivery agent.
     */
    private String phoneNumber;

    /**
     * Address of the delivery agent.
     */
    private String address;

    /**
     * Password (usually encrypted or masked).
     */
    private String password;

    /**
     * Indicates whether the delivery agent is active.
     */
    private boolean isActive;

    private Role role;
}
