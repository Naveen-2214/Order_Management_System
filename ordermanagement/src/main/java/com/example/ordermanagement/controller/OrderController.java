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

import com.example.ordermanagement.dto.orderdto.OrderRequestDto;
import com.example.ordermanagement.dto.orderdto.OrderResponseDto;
import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.model.enums.PaymentType;
import com.example.ordermanagement.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller responsible for handling all Order-related APIs.
 *
 * <p>
 * This controller exposes endpoints to:
 * <ul>
 *   <li>Place an order</li>
 *   <li>Fetch orders (all / by orderId / by customerId)</li>
 *   <li>Manage order lifecycle (PACKED, SHIPPED, DELIVERED, CANCELLED)</li>
 *   <li>Assign delivery agents</li>
 *   <li>Checkout from cart (single product / full cart)</li>
 * </ul>
 *
 * <p>
 * All business logic is delegated to {@link OrderService}.
 */
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    /** Service layer dependency */
    private final OrderService orderService;

    /**
     * Places a new order directly using request payload.
     *
     * @param orderRequest order request DTO
     * @return created order response
     */
    @PostMapping
    public ResponseEntity<OrderResponseDto> placeAnOrder(@Valid @RequestBody OrderRequestDto orderRequest) {

        log.info("Request received to place a new order");

        OrderResponseDto response =
                orderService.placeAnOrder(orderRequest);

        log.info("Order placed successfully with ID: {}",
                response.getOrderId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Fetches all orders.
     *
     * @return list of orders
     */
    @GetMapping
    public ResponseEntity<List<OrderResponseDto>> getAllOrders() {

        log.info("Request received to fetch all orders");

        List<OrderResponseDto> response =
                orderService.getAllOrders();

        log.info("Fetched {} orders", response.size());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Fetches an order by orderId.
     *
     * @param orderId order identifier
     * @return order details
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable String orderId) {

        log.info("Request received to fetch order with ID: {}",
                orderId);

        Order response =
                orderService.getOrderById(orderId);

        log.info("Order found with ID: {}", orderId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Fetches all orders for a given customer.
     *
     * @param customerId customer identifier
     * @return list of customer orders
     */
    @GetMapping("/customerId/{customerId}")
    public ResponseEntity<List<Order>> getOrdersByCustomerId(@PathVariable String customerId) {

        log.info("Request received to fetch orders by customerId: {}",
                customerId);

        List<Order> response =
                orderService.getOrdersByCustomerId(customerId);

        log.info("Fetched {} orders for customerId: {}",
                response.size(), customerId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Deletes (soft delete) an order by orderId.
     *
     * @param orderId order identifier
     * @return confirmation message
     */
    @DeleteMapping("/{orderId}")
    public ResponseEntity<Map<String, String>> deleteOrderById(@PathVariable String orderId) {

        log.info("Request received to delete order with ID: {}",
                orderId);

        Map<String, String> response =
                orderService.deleteOrderById(orderId);

        log.info("Order deleted successfully with ID: {}",
                orderId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Marks an order as PACKED.
     *
     * @param orderId order identifier
     * @return updated order
     */
    @PatchMapping("/{orderId}/pack")
    public ResponseEntity<Order> markPacked(@PathVariable String orderId) {

        log.info("Request received to mark order as PACKED. Order ID: {}",
                orderId);

        Order response =
                orderService.markPacked(orderId);

        log.info("Order marked as PACKED. Order ID: {}",
                orderId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Marks an order as SHIPPED.
     *
     * @param orderId order identifier
     * @return updated order
     */
    @PatchMapping("/{orderId}/ship")
    public ResponseEntity<Order> markShipped(@PathVariable String orderId) {

        log.info("Request received to mark order as SHIPPED. Order ID: {}",
                orderId);

        Order response =
                orderService.markShipped(orderId);

        log.info("Order marked as SHIPPED. Order ID: {}",
                orderId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Marks an order as DELIVERED.
     *
     * @param orderId order identifier
     * @return updated order
     */
    @PatchMapping("/{orderId}/deliver")
    public ResponseEntity<Order> markDelivered(@PathVariable String orderId) {

        log.info("Request received to mark order as DELIVERED. Order ID: {}",
                orderId);

        Order response =
                orderService.markDelivered(orderId);

        log.info("Order marked as DELIVERED. Order ID: {}",
                orderId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Cancels an order.
     *
     * @param orderId order identifier
     * @return canceled order
     */
    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<Order> cancelOrder(@PathVariable String orderId) {

        log.info("Request received to cancel order. Order ID: {}",
                orderId);

        Order response =
                orderService.cancelOrder(orderId);

        log.info("Order cancelled successfully. Order ID: {}",
                orderId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @PatchMapping("{orderId}/return")
    public ResponseEntity<Order> returnOrder(@PathVariable String orderId) {
        log.info("Request received to return order. Order ID: {}",
                orderId);
        Order response = orderService.returnOrder(orderId);
        log.info("Order returned successfully. Order ID: {}",
                orderId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
    /**
     * Assigns a delivery agent to an order manually.
     *
     * @param orderId order identifier
     * @param deliveryBoyId delivery agent identifier
     * @return updated order
     */
    @PatchMapping("/{orderId}/agentAssign/{deliveryBoyId}")
    public ResponseEntity<Order> assignAgent(@PathVariable String orderId, @PathVariable String deliveryBoyId) {

        log.info("Request received to assign delivery agent. Order ID: {}",
                orderId);

        Order response =
                orderService.setDeliveryBoyToOrder(orderId, deliveryBoyId);

        log.info("Delivery agent assigned successfully. Order ID: {}",
                orderId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Checkout all items from cart and place a single order.
     *
     * @param customerId customer identifier
     * @param paymentType payment method
     * @return created order
     */
    @PostMapping("/{customerId}/checkout/all")
    public ResponseEntity<OrderResponseDto> checkoutAll(@PathVariable String customerId, @RequestParam PaymentType paymentType) {

        OrderResponseDto response =
                orderService.placeOrderFromCart(
                        customerId,
                        true,
                        paymentType
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Checkout a single product from cart.
     *
     * @param customerId customer identifier
     * @param productId product identifier
     * @return created order
     */
    @PostMapping("/{customerId}/checkout/{productId}")
    public ResponseEntity<OrderResponseDto> checkoutOne(@PathVariable String customerId, @PathVariable String productId, @RequestParam Integer quantity, @RequestParam PaymentType paymentType) {

        OrderResponseDto response =
                orderService.placeOrderForOneItem(
                        customerId,
                        productId,
                        quantity,
                        paymentType
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Fetches all orders assigned to a delivery agent.
     *
     * @param deliveryBoyId delivery agent identifier
     * @return list of assigned orders
     */
    @GetMapping("/assigned/{deliveryBoyId}")
    public ResponseEntity<List<OrderResponseDto>> assignedDeliveryBoy(@PathVariable String deliveryBoyId) {

        log.info("Request received to fetch orders assigned to delivery agent: {}",
                deliveryBoyId);

        List<OrderResponseDto> response =
                orderService.assignedDeliveryBoy(deliveryBoyId);

        log.info("Fetched {} orders assigned to delivery agent: {}",
                response.size(), deliveryBoyId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
