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

package com.example.ordermanagement.repository;

import com.example.ordermanagement.model.Admin;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for performing CRUD operations on the {@link Admin} collection.
 *
 * <p>This interface extends {@link MongoRepository}, providing built-in methods such as:
 * <ul>
 *     <li>save()</li>
 *     <li>findById()</li>
 *     <li>findAll()</li>
 *     <li>deleteById()</li>
 * </ul>
 * and more.</p>
 *
 * <p>Additionally, custom query methods are defined to support soft-delete filtering
 * by checking the <code>isDeleted</code> flag.</p>
 */
@Repository
public interface AdminRepository extends MongoRepository<Admin, String> {

    @Query(value = "{'email': ?0, 'isDeleted': false}")
    Optional<Admin> findByEmailAndIsDeletedFalse(String email);
}