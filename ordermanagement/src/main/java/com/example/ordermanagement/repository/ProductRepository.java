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

import com.example.ordermanagement.model.Product;
import com.example.ordermanagement.dto.productdto.ProductResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for performing CRUD and custom operations on {@link Product} documents.
 *
 * <p>This interface extends {@link MongoRepository}, giving access to standard operations
 * such as saving, deleting, and retrieving products. Custom queries are defined to support
 * soft-delete logic and lookup by the business-facing product ID (<code>productId</code>).</p>
 *
 * <p>All custom queries exclude records where <code>isDeleted = true</code>,
 * ensuring only active products are returned.</p>
 */
@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    /**
     * Finds a single product using its external business-aligned product ID.
     *
     * <p>The <code>productId</code> field is distinct from MongoDB’s internal document ID.
     * It is generated in the format <b>PROD-XXXXXX</b>. This method also ensures the product
     * is not soft-deleted.</p>
     *
     * <p>The result is wrapped inside an {@link Optional} to allow safety checks
     * for missing products.</p>
     *
     * @param productId the unique business identifier of the product (e.g., "PROD-A12FBC")
     * @return an Optional containing the matching product if found and active
     */
    @Query("{'productId': ?0, 'isDeleted': false}")
    Optional<ProductResponseDto> findProductById(String productId);

    @Query(value = "{ 'isDeleted': false }")
    Page<ProductResponseDto> findProductsByPagination(Pageable pageable);

    @Query(value = "{'$or': [{ 'title': { $regex: ?0, $options: 'i' } }, {'description': {$regex: ?0, $options:  'i' }}], 'category': ?1, 'isDeleted': false}")
    Page<ProductResponseDto> findByNameContainingIgnoreCaseAndCategory(String name, String category, Pageable pageable);

    @Query(value = "{'$or': [ { 'title': { $regex: ?0, $options: 'i' } }, { 'description': { $regex: ?0, $options: 'i' } } ],'isDeleted': false }")
    Page<ProductResponseDto> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query(value = "{'category': ?0, 'isDeleted': false}")
    Page<ProductResponseDto> findByCategory(String category, Pageable pageable);
}
