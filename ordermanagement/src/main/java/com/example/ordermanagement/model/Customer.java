/** -----------------------------------------------------------------------------
 * Copyright (c) 2025 Phenom
 * © 2025 Online Grocery Delivery System
 * All rights reserved.
 *
 * This file is part of Online Grocery Delivery System.
 * Unauthorized copying, modification, or distribution of this file,
 * via any medium is strictly prohibited.
 *
 * Author  : Naveen
 * Created : 05.12.2025
 * -----------------------------------------------------------------------------*/
package com.example.ordermanagement.model;

import com.example.ordermanagement.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents a customer entity in the Order Management System.
 *
 * <p>
 * This entity stores customer profile information such as name, email,
 * phone number, and address. The data is persisted in the MongoDB
 * {@code customer} collection.
 * </p>
 *
 * <p>
 * The class follows a <b>soft-delete</b> strategy using {@code isDeleted},
 * allowing records to be logically removed without physical deletion.
 * </p>
 *
 * <p>
 * Lombok annotations are used to reduce boilerplate code.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "customer")
public class Customer {

    /**
     * Internal MongoDB document identifier.
     *
     * <p>
     * This ID is generated automatically by MongoDB and is used only
     * for database-level identification.
     * </p>
     */
    @Id
    private String id;

    /**
     * System-generated customer reference ID.
     *
     * <p>
     * Example format: {@code CUS-3F92AB}
     * </p>
     *
     * <p>
     * Used externally for API communication instead of MongoDB's internal ID.
     * </p>
     */
    private String customerId;

    /**
     * Full name of the customer.
     *
     * <p>
     * Must not be blank. Validation is enforced at the API layer.
     * </p>
     */
    private String name;

    /**
     * Email address of the customer.
     *
     * <p>
     * Must be a valid email format and cannot be blank.
     * </p>
     */
    private String email;

    /**
     * Contact phone number of the customer.
     *
     * <p>
     * Stored as a string to preserve formatting and avoid numeric issues.
     * </p>
     */
    private String phoneNumber;

    /**
     * Residential address of the customer.
     */
    private String address;

    /**
     * Encrypted password of the customer.
     *
     * <p>
     * Passwords should always be stored in encrypted/hashed form.
     * Plain-text storage is strongly discouraged.
     * </p>
     */
    private String password;

    /**
     * Soft-delete indicator.
     *
     * <p>
     * When {@code true}, the customer is considered inactive/deleted,
     * but the record remains in the database.
     * </p>
     */
    private boolean isDeleted = false;

    /**
     * Role of the customer for authorization purposes.
     */
    private Role role = Role.CUSTOMER;
}
