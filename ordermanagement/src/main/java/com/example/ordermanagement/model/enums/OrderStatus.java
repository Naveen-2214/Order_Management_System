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
 * Enum representing the different lifecycle states of an order
 * within the Order Management System.
 *
 * <p>These states define how an order progresses from the moment it is created
 * until it is either delivered or canceled. The system updates the status
 * based on business logic involving stock checks, delivery boy assignment,
 * and user or system actions.</p>
 *
 * <ul>
 *     <li>{@link #PLACED} – Order is created and validated successfully</li>
 *     <li>{@link #PACKED} – Order is packed and ready for shipment</li>
 *     <li>{@link #SHIPPED} – Order has been handed over to a delivery boy</li>
 *     <li>{@link #DELIVERED} – Order has been delivered to the customer</li>
 *     <li>{@link #CANCELLED} – Order was canceled by the system or customer</li>
 * </ul>
 *
 * <p>These statuses are essential for tracking order progress and managing
 * delivery agent availability.</p>
 */
public enum OrderStatus {
    /**
     * Order has been created, validated, and accepted by the system.
     * At this stage, stock is reduced but delivery assignment may not be done yet.
     */
    PLACED,

    /**
     * Order has been packed and prepared for shipping.
     * Usually follows delivery agent assignment.
     */
    PACKED,

    /**
     * Order has been handed over to an assigned delivery boy and is on the way.
     */
    SHIPPED,

    /**
     * Order has been successfully delivered to the customer.
     * Delivery boy becomes FREE after this status update.
     */
    DELIVERED,

    /**
     * Order has been canceled either by the customer or due to system rules.
     * Stock is restored, and if assigned, the delivery boy becomes FREE.
     */
    CANCELLED,

    /**
     * Order has been returned by the customer
     * Stock is restored to that product
     */
    RETURNED,
}
