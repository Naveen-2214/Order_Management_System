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

import com.example.ordermanagement.model.DeliveryBoy;
import com.example.ordermanagement.dto.deliveryboydto.DeliveryBoyResponseDto;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link DeliveryBoy} entities in MongoDB.
 *
 * <p>This interface extends {@link MongoRepository}, providing standard CRUD operations.
 * Additional custom queries are included to support soft-delete filtering and to
 * retrieve delivery agents using their business identifier (<code>deliveryBoyId</code>).</p>
 */
@Repository
public interface DeliveryBoyRepository extends MongoRepository<DeliveryBoy, String> {

    /**
     * Retrieves all delivery agents whose <code>isDeleted</code> flag is not set to true.
     *
     * <p>This supports soft-delete logic by ensuring only active delivery agents are returned.</p>
     *
     * @return a list of all active (non-deleted) delivery agents
     */
    @Query("{'isActive': false}")
    List<DeliveryBoyResponseDto> findAllAgents();

    @Query("{'deliveryBoyStatus': 'FREE','isActive': true}")
    List<DeliveryBoyResponseDto> findActiveAgents();

    /**
     * Finds a specific delivery agent using the system-generated business ID.
     *
     * <p>The <code>deliveryBoyId</code> field is distinct from MongoDB's internal <code>id</code>.</p>
     * <p>The query also ensures the agent has not been soft-deleted.</p>
     *
     * @param deliveryBoyId the unique external identifier for a delivery boy (e.g., "BOY-12ABCD")
     * @return the matching DeliveryBoy entity if found and active; otherwise null
     */
    @Query("{'deliveryBoyId': ?0}")
    DeliveryBoyResponseDto findDeliveryBoyById(String deliveryBoyId);

    @Query("{'email': ?0}")
    Optional<DeliveryBoyResponseDto> findDeliveryBoyByEmail(String email);

}
