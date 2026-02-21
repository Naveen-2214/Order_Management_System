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

package com.example.ordermanagement.model.enums;

/**
 * Enum representing the availability status of a delivery boy in the system.
 *
 * <p>This status is used to determine whether a delivery agent can be assigned
 * to a new order or is currently busy delivering another one.</p>
 *
 * <ul>
 *     <li>{@link #FREE} – Delivery boy is available for a new assignment</li>
 *     <li>{@link #BUSY} – Delivery boy is currently handling an active delivery</li>
 * </ul>
 *
 * <p>The system updates this status automatically when orders are placed,
 * shipped, delivered, or canceled.</p>
 */
public enum DeliveryBoyStatus {
    /**
     * Indicates that the delivery boy is available to take a new order assignment.
     */
    FREE,

    /**
     * Indicates that the delivery boy is currently assigned and cannot take new orders.
     */
    BUSY
}
