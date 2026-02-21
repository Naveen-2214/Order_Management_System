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

import com.example.ordermanagement.dto.productdto.ProductResponseDto;
import com.example.ordermanagement.model.Cart;
import com.example.ordermanagement.model.CartItem;
import com.example.ordermanagement.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.Optional;

/**
 * Service class responsible for handling all Cart related operations.
 *
 * <p>
 * This service manages:
 * <ul>
 *   <li>Creating a cart for a customer</li>
 *   <li>Adding products to cart</li>
 *   <li>Increasing / decreasing product quantity</li>
 *   <li>Removing products from cart</li>
 *   <li>Clearing the cart</li>
 *   <li>Calculating total price including shipping charges</li>
 * </ul>
 *
 * <p>
 * Business rules:
 * <ul>
 *   <li>Each customer has exactly one active cart</li>
 *   <li>Shipping price is fixed</li>
 *   <li>If product quantity becomes 1 and user decreases, product is removed</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final CartRepository cartRepository;
    private final ProductService productService;

    /** Fixed shipping price added to every cart */
    private static final BigDecimal SHIPPING_PRICE = BigDecimal.valueOf(20.00);

    /**
     * Fetches the cart for a given customer.
     *
     * <p>If cart does not exist, a new cart is created and persisted.</p>
     *
     * @param customerId unique customer identifier
     * @return existing or newly created Cart
     */
    public Cart getCart(String customerId) {
        return cartRepository.findByCustomerId(customerId)
                .orElseGet(() -> {
                    log.info("Cart not found for customer {}, creating new cart", customerId);

                    Cart cart = new Cart();
                    cart.setCustomerId(customerId);
                    cart.setTotalPrice(BigDecimal.ZERO);

                    return cartRepository.save(cart);
                });
    }

    /**
     * Adds a product to the customer's cart.
     *
     * <p>
     * If the product already exists in the cart, quantity is increased.
     * Otherwise, a new CartItem is created.
     * </p>
     *
     * @param customerId customer identifier
     * @param productId  product identifier
     * @param quantity   quantity to add
     * @return updated Cart
     */
    public Cart addToCart(String customerId, String productId, int quantity) {

        Cart cart = getCart(customerId);

        // Fetch product details from ProductService
        ProductResponseDto product = productService.getProductById(productId);

        // Check if product already exists in cart
        Optional<CartItem> existing =
                cart.getItems().stream()
                        .filter(i -> i.getProductId().equals(productId))
                        .findFirst();

        if (existing.isPresent()) {
            // Product already exists → increase quantity
            existing.get().setQuantity(existing.get().getQuantity() + quantity);
        } else {
            // New product → add new CartItem
            cart.getItems().add(
                    new CartItem(
                            productId,
                            product.getTitle(),
                            product.getPrice(),
                            quantity,
                            product.getImageUrl()
                    )
            );
        }

        // Recalculate total price including shipping
        cart.setTotalPrice(calculateTotal(cart));

        return cartRepository.save(cart);
    }

    /**
     * Decreases the quantity of a product in the cart.
     *
     * <p>
     * If quantity becomes 1 and user decreases again,
     * the product is removed from the cart.
     * </p>
     *
     * @param customerId customer identifier
     * @param productId  product identifier
     * @param quantity   quantity to decrease (currently not used, kept for future extension)
     * @return updated Cart
     */
    public Cart decreaseQuantity(String customerId, String productId, Integer quantity) {

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        // Iterator used to safely remove elements while iterating
        Iterator<CartItem> iterator = cart.getItems().iterator();

        while (iterator.hasNext()) {
            CartItem item = iterator.next();

            if (item.getProductId().equals(productId)) {

                if (item.getQuantity() > 1) {
                    // Decrease quantity if more than 1
                    item.setQuantity(item.getQuantity() - 1);
                } else {
                    // Quantity == 1 → remove item from cart
                    iterator.remove();
                }
                break;
            }
        }

        // Recalculate total price after quantity change
        recalculateTotal(cart);

        return cartRepository.save(cart);
    }

    /**
     * Recalculates total price of the cart.
     *
     * <p>
     * Total = sum(price × quantity) + shipping price
     * </p>
     *
     * @param cart cart whose total needs recalculation
     */
    private void recalculateTotal(Cart cart) {
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {
            total = total.add(
                    item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }

        // NOTE: BigDecimal is immutable, add() must be reassigned
        total = total.add(SHIPPING_PRICE);

        cart.setTotalPrice(total);
    }

    /**
     * Removes a product completely from the cart.
     *
     * @param customerId customer identifier
     * @param productId  product identifier
     * @return updated Cart
     */
    public Cart removeFromCart(String customerId, String productId) {

        Cart cart = getCart(customerId);

        // Remove matching product
        cart.getItems().removeIf(
                i -> i.getProductId().equalsIgnoreCase(productId)
        );

        // Recalculate total after removal
        cart.setTotalPrice(calculateTotal(cart));

        return cartRepository.save(cart);
    }

    /**
     * Calculates total cart price including shipping.
     *
     * @param cart cart object
     * @return total price with shipping
     */
    private BigDecimal calculateTotal(Cart cart) {

        BigDecimal total = cart.getItems().stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.add(SHIPPING_PRICE);
    }

    /**
     * Clears all items from the cart and resets total price.
     *
     * @param customerId customer identifier
     */
    public void clearCart(String customerId) {

        Cart cart = getCart(customerId);

        cart.getItems().clear();
        cart.setTotalPrice(BigDecimal.ZERO);

        cartRepository.save(cart);
    }
}
