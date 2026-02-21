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

package com.example.ordermanagement.controller;

import com.example.ordermanagement.dto.productdto.ProductRequestDto;
import com.example.ordermanagement.dto.productdto.ProductResponseDto;
import com.example.ordermanagement.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST controller responsible for handling Product-related APIs.
 *
 * <p>
 * This controller provides endpoints to:
 * <ul>
 *   <li>Add a new product</li>
 *   <li>Add products in bulk</li>
 *   <li>Fetch products with pagination</li>
 *   <li>Fetch product by ID</li>
 *   <li>Update product details (price, quantity, rating)</li>
 *   <li>Delete (soft delete) a product</li>
 * </ul>
 *
 * <p>
 * All business logic is delegated to {@link ProductService}.
 */
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:*")
public class ProductController {

    /** Service layer dependency */
    private final ProductService productService;

    /**
     * Adds a new product to the system.
     *
     * <p>
     * The request body is validated using {@link Valid}. If validation fails,
     * a validation exception will be thrown automatically by Spring.
     *
     * @param product product creation request payload
     * @return created product with HTTP 201 CREATED
     */
    @PostMapping
    public ResponseEntity<ProductResponseDto> addProduct(@Valid @RequestBody ProductRequestDto product) {

        log.info("Request received to add product");

        ProductResponseDto response =
                productService.addProduct(product);

        log.info("Product added successfully with ID: {}",
                response.getProductId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Adds multiple products in a single request.
     *
     * <p>
     * If the list is empty or null, the service layer throws an exception.
     *
     * @param products list of product request DTOs
     * @return list of created products with HTTP 201 CREATED
     */
    @PostMapping("/bulk")
    public ResponseEntity<List<ProductResponseDto>> addBulkProduct(@Valid @RequestBody List<ProductRequestDto> products) {

        log.info("Request received to add bulk products");

        List<ProductResponseDto> response =
                productService.addBulkProducts(products);

        log.info("Bulk products added successfully. Count: {}",
                response.size());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Fetches products using pagination.
     *
     * <p>
     * The page size is controlled by the service layer.
     *
     * @param page page number (0-based index)
     * @return paginated list of products
     */
    @GetMapping("/get")
    public ResponseEntity<Page<ProductResponseDto>> getProducts(@RequestParam(defaultValue = "") String search, @RequestParam(defaultValue = "ALL") String category, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "9") int size) {

        log.info("Request received to fetch products for page: {}",
                page);

        Page<ProductResponseDto> response =
                productService.getProductsByPage(search, category, page, size);

        log.info("Fetched {} products for page {}",
                response.getContent().size(), page);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Fetches a product by its unique productId.
     *
     * @param productId product identifier
     * @return product details if found
     */
    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponseDto> getProductById(@PathVariable String productId) {

        log.info("Request received to fetch product with ID: {}",
                productId);

        ProductResponseDto response =
                productService.getProductById(productId);

        log.info("Product found with ID: {}", productId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Updates product details such as quantity, price, or rating.
     *
     * <p>
     * Only fields provided in the request body will be updated.
     * If no fields are provided, the service throws an exception.
     *
     * @param productId product identifier
     * @param updateDetails product update payload
     * @return updated product details
     */
    @PatchMapping("/{productId}")
    public ResponseEntity<ProductResponseDto> changeProductDetails(@PathVariable String productId, @Valid @RequestBody ProductRequestDto updateDetails) {

        log.info("Request received to update product with ID: {}",
                productId);

        ProductResponseDto response =
                productService.changeProductDetails(
                        productId,
                        updateDetails
                );

        log.info("Product updated successfully with ID: {}",
                productId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Deletes (soft deletes) a product by its ID.
     *
     * <p>
     * The product is not physically removed from the database.
     * Instead, it is marked as deleted.
     *
     * @param productId product identifier
     * @return success message
     */
    @DeleteMapping("/{productId}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable String productId) {

        log.info("Request received to delete product with ID: {}",
                productId);

        Map<String, String> response =
                productService.deleteProduct(productId);

        log.info("Product deleted successfully with ID: {}",
                productId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
