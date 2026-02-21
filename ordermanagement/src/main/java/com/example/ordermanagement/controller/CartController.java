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

import com.example.ordermanagement.model.Cart;
import com.example.ordermanagement.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller responsible for handling Cart-related operations.
 *
 * <p>
 * This controller exposes APIs to:
 * <ul>
 *   <li>Fetch a customer's cart</li>
 *   <li>Add products to cart</li>
 *   <li>Decrease product quantity in cart</li>
 *   <li>Remove a product from cart</li>
 *   <li>Clear the entire cart</li>
 * </ul>
 *
 * <p>
 * All cart operations are delegated to {@link CartService}.
 * Cross-origin requests are allowed from the frontend (React app).
 */
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Slf4j
public class CartController {

    /** Service layer for cart business logic */
    private final CartService cartService;

    /**
     * Fetches the cart for a given customer.
     *
     * <p>
     * If the cart does not exist, a new cart is created and returned.
     *
     * @param customerId unique identifier of the customer
     * @return cart details wrapped in {@link ResponseEntity}
     */
    @GetMapping("/{customerId}")
    public ResponseEntity<Cart> getCart(@PathVariable String customerId) {
        log.info("Fetching cart for customer ID: {}", customerId);

        Cart response = cartService.getCart(customerId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Adds a product to the customer's cart.
     *
     * <p>
     * If the product already exists in the cart, its quantity is increased.
     * Otherwise, a new cart item is created.
     *
     * @param customerId unique identifier of the customer
     * @param productId unique identifier of the product
     * @param quantity quantity to be added
     * @return updated cart after addition
     */
    @PostMapping("/{customerId}/add/{productId}")
    public ResponseEntity<Cart> addToCart(@PathVariable String customerId, @PathVariable String productId, @RequestParam Integer quantity) {

        log.info("Adding product {} (qty: {}) to cart for customer {}",
                productId, quantity, customerId);

        Cart response = cartService.addToCart(customerId, productId, quantity);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Decreases the quantity of a product in the cart.
     *
     * <p>
     * If the product quantity becomes 1 and is decreased,
     * the product is removed from the cart.
     *
     * @param customerId unique identifier of the customer
     * @param productId unique identifier of the product
     * @param quantity quantity to decrease (currently unused but kept for extensibility)
     * @return updated cart after quantity change
     */
    @PatchMapping("/{customerId}/decrease/{productId}")
    public ResponseEntity<Cart> decreaseQuantity(@PathVariable String customerId, @PathVariable String productId, @RequestParam Integer quantity) {

        log.info("Decreasing quantity of product {} in cart for customer {}",
                productId, customerId);

        Cart response = cartService.decreaseQuantity(customerId, productId, quantity);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Removes a specific product from the customer's cart.
     *
     * @param customerId unique identifier of the customer
     * @param productId unique identifier of the product
     * @return updated cart after removal
     */
    @DeleteMapping("/{customerId}/remove/{productId}")
    public ResponseEntity<Cart> removeFromCart(@PathVariable String customerId, @PathVariable String productId) {

        log.info("Removing product {} from cart for customer {}",
                productId, customerId);

        Cart response = cartService.removeFromCart(customerId, productId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Clears all items from the customer's cart.
     *
     * <p>
     * After this operation, the cart will be empty
     * and total price will be reset.
     *
     * @param customerId unique identifier of the customer
     */
    @DeleteMapping("/{customerId}/clear")
    public void clearCart(@PathVariable String customerId) {
        log.info("Clearing cart for customer ID: {}", customerId);

        cartService.clearCart(customerId);
    }
}
