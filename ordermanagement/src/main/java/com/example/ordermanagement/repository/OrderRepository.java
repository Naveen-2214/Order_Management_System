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

import com.example.ordermanagement.dto.orderdto.OrderResponseDto;
import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.model.enums.OrderStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for performing persistence operations on Order documents.
 *
 * <p>This repository uses Spring Data MongoDB and includes custom queries through
 * the {@link Query} annotation, mainly to enforce soft-delete behavior across read operations.</p>
 *
 * <p><b>Soft Delete Logic:</b><br>
 * All read queries explicitly exclude documents where {@code isDeleted = true}.
 * This allows retaining records for audit purposes while hiding them from normal reads.</p>
 */
@Repository
public interface OrderRepository extends MongoRepository<Order, String> {

    /**
     * Retrieves all non-deleted orders.
     *
     * <p>Query filter:
     * <ul>
     *   <li>{@code isDeleted != true}</li>
     * </ul>
     * </p>
     *
     * @return a list of active {@link Order} documents
     */
    @Query("{'isDeleted': false}")
    List<OrderResponseDto> findAllOrders();

    @Query("{'customerId': ?0, 'isDeleted': false}")
    List<Order> findOrdersByCustomerId(String customerId);

    @Query("{'deliveryBoyId': ?0, 'isDeleted': false}")
    List<OrderResponseDto> findOrdersByDeliveryBoyId(String deliveryBoyId);

    /**
     * Retrieves a single order by its business-facing {@code orderId}
     * (not the internal MongoDB _id), ensuring the order is not soft-deleted.
     *
     * <p>Query filter:
     * <ul>
     *   <li>{@code orderId == ?0}</li>
     *   <li>{@code isDeleted != true}</li>
     * </ul>
     * </p>
     *
     * @param orderId external order identifier (e.g., ORD-ABC123)
     * @return Optional containing the found {@link Order} or empty if not found
     */
    @Query("{'orderId': ?0, 'isDeleted': {$ne:true}}")
    Optional<Order> findOrderById(String orderId);

}
