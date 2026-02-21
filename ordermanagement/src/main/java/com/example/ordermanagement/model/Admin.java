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
 * Created : 21.01.2026
 * -----------------------------------------------------------------------------*/
package com.example.ordermanagement.model;

import com.example.ordermanagement.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents an admin entity in the Order Management System.
 *
 * <p>
 * This entity stores admin profile information such as name, email,
 * phone number, and address. The data is persisted in the MongoDB
 * {@code admin} collection.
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
@Document(collection = "admin")
public class Admin {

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
     * System-generated admin reference ID.
     *
     * <p>
     * Example format: {@code ADM-3F92AB}
     * </p>
     *
     * <p>
     * Used externally for API communication instead of MongoDB's internal ID.
     * </p>
     */
    private String adminId;

    /**
     * Full name of the admin.
     *
     * <p>
     * Must not be blank. Validation is enforced at the API layer.
     * </p>
     */
    private String name;

    /**
     * Email address of the admin.
     *
     * <p>
     * Must be a valid email format and cannot be blank.
     * </p>
     */
    private String email;

    /**
     * Contact phone number of the admin.
     *
     * <p>
     * Stored as a string to preserve formatting and avoid numeric issues.
     * </p>
     */
    private String phoneNumber;

    /**
     * Residential address of the admin.
     */
    private String address;

    /**
     * Encrypted password of the admin.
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
     * When {@code true}, the admin is considered inactive/deleted,
     * but the record remains in the database.
     * </p>
     */
    private boolean isDeleted = false;

    /**
     * Role of the admin for authorization purposes.
     */
    private Role role = Role.ADMIN;
}