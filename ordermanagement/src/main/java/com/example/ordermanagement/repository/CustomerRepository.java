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

package com.example.ordermanagement.repository;

import com.example.ordermanagement.model.Customer;
import com.example.ordermanagement.dto.customerdto.CustomerResponseDto;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for performing CRUD operations on the {@link Customer} collection.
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
public interface CustomerRepository extends MongoRepository<Customer, String> {

    /**
     * Retrieves all customers whose <code>isDeleted</code> flag is not set to true.
     *
     * <p>This custom query ensures soft-deleted customers are not returned.</p>
     *
     * @return a list of active (non-deleted) customers
     */
    @Query("{'isDeleted': false}")
    List<CustomerResponseDto> findAllCustomers();

    /**
     * Finds a customer by their business/customer ID and ensures the record is not soft-deleted.
     *
     * <p>The field <code>customerId</code> is a unique business identifier separate from MongoDB's
     * internal <code>id</code> field.</p>
     *
     * @param customerId the external customer identifier (e.g., "CUS-A1B2C3")
     * @return the matching customer if found and not deleted; otherwise null
     */
    @Query("{'customerId': ?0, 'isDeleted': false}")
    Optional<CustomerResponseDto> findCustomerById(String customerId);

    @Query("{'email': ?0, 'isDeleted': false}")
    Optional<CustomerResponseDto> findCustomerByEmail(String email);

}
