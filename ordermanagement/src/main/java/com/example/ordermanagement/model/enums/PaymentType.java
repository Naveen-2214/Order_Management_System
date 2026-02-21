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
 * Enum representing the available payment methods for placing an order.
 *
 * <p>This is used in the order placement process to determine how the
 * customer intends to pay for the order. The system may implement different
 * flows based on the selected payment type (e.g., verifying online payment
 * before confirming the order).</p>
 *
 * <ul>
 *     <li>{@link #COD} – Cash on Delivery</li>
 *     <li>{@link #CARD} – Payment completed by card before delivery</li>
 *     <li>{@link #UPI} - payment completed by UPI before delivery</li>
 * </ul>
 */
public enum PaymentType {
    /**
     * Cash on Delivery — customer will pay after receiving the order.
     * <p>This method requires no pre-verification.</p>
     */
    COD,

    /**
     * Card payment — customer pays digitally before order confirmation.
     * <p>The system may validate the transaction before updating order status.</p>
     */
    CARD,

    /**
     * UPI payment — customer pays digitally before order confirmation.
     * <p>The system may validate the transaction before updating order status.</p>
     */
    UPI
}
