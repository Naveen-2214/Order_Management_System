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

package com.example.ordermanagement.service;

import com.example.ordermanagement.exceptionhandler.*;
import com.example.ordermanagement.mapper.ProductMapper;
import com.example.ordermanagement.model.Product;
import com.example.ordermanagement.dto.productdto.ProductRequestDto;
import com.example.ordermanagement.dto.productdto.ProductResponseDto;
import com.example.ordermanagement.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service layer responsible for all Product-related business operations.
 *
 * <p>
 * This service handles:
 * <ul>
 *   <li>Adding single and bulk products</li>
 *   <li>Paginated product retrieval</li>
 *   <li>Updating product details</li>
 *   <li>Soft deletion of products</li>
 *   <li>Stock management (reduce / restore)</li>
 * </ul>
 *
 * <p>
 * Uses MongoDB atomic operations via {@link MongoTemplate}
 * to ensure consistency during stock updates.
 *
 * <p>
 * Designed for high testability and clean separation
 * between business logic and persistence.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    /** Repository for basic CRUD operations */
    private final ProductRepository productRepository;

    /** MongoTemplate for atomic update operations */
    private final MongoTemplate mongoTemplate;
    private final ProductMapper productMapper;

    /** Mongo field name constants */
    private static final String PRODUCT_ID = "productId";
    private static final String IS_DELETED = "isDeleted";
    private static final String QUANTITY = "quantity";

    /**
     * Adds a new product to the system.
     *
     * <p>
     * Generates a unique productId and persists the product.
     *
     * @param prod product request payload
     * @return saved product response
     */
    public ProductResponseDto addProduct(ProductRequestDto prod) {
        log.info("Adding new product");

        // Convert request DTO to entity
        Product product = ProductMapper.toEntity(prod);

        // Generate unique product ID
        product.setProductId(
                "PROD-" + UUID.randomUUID().toString()
                        .substring(0, 6)
                        .toUpperCase()
        );

        // Persist product
        productRepository.save(product);

        log.info("Product added successfully with ID: {}", product.getProductId());
        return ProductMapper.toResponse(product);
    }

    /**
     * Adds multiple products in a single request.
     *
     * <p>
     * Each product is saved individually to ensure
     * proper ID generation and validation.
     *
     * @param products list of products to add
     * @return list of saved products
     * @throws NoItemInProductsListToAddException if list is empty or null
     */
    public List<ProductResponseDto> addBulkProducts(List<ProductRequestDto> products) {
        log.info("Adding bulk products");

        if (products == null || products.isEmpty()) {
            log.warn("Bulk product list is empty or null");
            throw new NoItemInProductsListToAddException(
                    "No items in list to add products"
            );
        }

        List<ProductResponseDto> responseList = new ArrayList<>();

        // Save products one by one
        for (ProductRequestDto product : products) {
            responseList.add(addProduct(product));
        }

        log.info("Bulk products added. Count: {}", responseList.size());
        return responseList;
    }

    /**
     * Fetches products using pagination.
     *
     * <p>
     * Always returns exactly 9 products per page.
     *
     * @param pageNumber page index (0-based)
     * @return paginated list of products
     */
    public Page<ProductResponseDto> getProductsByPage(String search, String category, int pageNumber, int size) {

        Pageable pageable = PageRequest.of(pageNumber, size);

        boolean hasSearch = search != null && !search.isBlank();
        boolean hasCategory = category != null && !category.equalsIgnoreCase("ALL");

        if (hasSearch && hasCategory) {
            return productRepository
                    .findByNameContainingIgnoreCaseAndCategory(
                            search,
                            category,
                            pageable
                    );
        }

        if (hasSearch) {
            return productRepository
                    .findByNameContainingIgnoreCase(search, pageable);
        }

        if (hasCategory) {
            return productRepository
                    .findByCategory(category, pageable);
        }

        return productRepository.findProductsByPagination(pageable);
    }


    /**
     * Fetches a product by productId.
     *
     * @param productId unique product identifier
     * @return product details
     * @throws ProductNotFoundException if product does not exist
     */
    public ProductResponseDto getProductById(String productId) {
        log.info("Fetching product with ID: {}", productId);

        return productRepository.findProductById(productId)
                .orElseThrow(() -> {
                    log.warn("Product not found with ID: {}", productId);
                    return new ProductNotFoundException("Product not found");
                });
    }

    /**
     * Updates product fields selectively.
     *
     * <p>
     * Only non-null fields from request will be updated.
     *
     * @param productId product identifier
     * @param updateDetails fields to update
     * @return updated product
     * @throws InvalidArgumentException if no fields provided
     * @throws ProductNotFoundException if product not found
     */
    public ProductResponseDto changeProductDetails(String productId, ProductRequestDto updateDetails) {

        log.info("Updating product details for ID: {}", productId);

        Query query = new Query(
                Criteria.where(PRODUCT_ID)
                        .is(productId)
                        .and(IS_DELETED)
                        .is(false)
        );

        Update update = new Update()
                .set("title", updateDetails.getTitle())
                .set("description", updateDetails.getDescription())
                .set("price", updateDetails.getPrice())
                .set("category", updateDetails.getCategory())
                .set("imageUrl", updateDetails.getImageUrl())
                .set("rating", updateDetails.getRating())
                .set(QUANTITY, updateDetails.getQuantity());

        Product product = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Product.class
        );

        if (product == null) {
            log.error("Product not found or already deleted: {}", productId);
            throw new ProductNotFoundException("Product Not found");
        }

        log.info("Product updated successfully with ID: {}", productId);
        return ProductMapper.toResponse(product);
    }

    /**
     * Soft deletes a product.
     *
     * <p>
     * Marks product as deleted instead of physical removal.
     *
     * @param productId product identifier
     * @return success message
     */
    public Map<String, String> deleteProduct(String productId) {
        log.info("Deleting product with ID: {}", productId);

        Query query = new Query(
                Criteria.where(PRODUCT_ID)
                        .is(productId)
                        .and(IS_DELETED)
                        .is(false)
        );

        Update update = new Update().set(IS_DELETED, true);

        Product product = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Product.class
        );

        if (product == null) {
            log.warn("Attempted to delete non-existing product: {}", productId);
            throw new ProductNotFoundException("Product Not found");
        }

        log.info("Product deleted successfully with ID: {}", productId);
        return Map.of("message", "Successfully Deleted Product Details");
    }

    /**
     * Reduces product stock atomically.
     *
     * @param productId product identifier
     * @param quantity quantity to reduce
     * @throws QuantityNotAvailableException if insufficient stock
     */
    public void reduceStock(String productId, int quantity) {
        log.debug("Reducing stock for product {} by {}", productId, quantity);

        Query q = new Query(
                Criteria.where(PRODUCT_ID)
                        .is(productId)
                        .and(QUANTITY)
                        .gte(quantity)
                        .and(IS_DELETED)
                        .is(false)
        );

        Update u = new Update().inc(QUANTITY, -quantity);

        Product updated = mongoTemplate.findAndModify(
                q,
                u,
                FindAndModifyOptions.options().returnNew(true),
                Product.class
        );

        if (updated == null) {
            log.error("Insufficient stock for product {}", productId);
            throw new QuantityNotAvailableException("Insufficient stock");
        }
    }

    /**
     * Restores stock after order cancellation.
     *
     * @param productId product identifier
     * @param quantity quantity to restore
     */
    public void restoreStock(String productId, int quantity) {
        log.debug("Restoring stock for product {} by {}", productId, quantity);

        Query q = new Query(
                Criteria.where(PRODUCT_ID)
                        .is(productId)
                        .and(IS_DELETED)
                        .is(false)
        );

        Update u = new Update().inc(QUANTITY, quantity);

        mongoTemplate.findAndModify(
                q,
                u,
                FindAndModifyOptions.options().returnNew(true),
                Product.class
        );
    }
}
