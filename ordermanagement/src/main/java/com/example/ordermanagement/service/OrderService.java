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

import com.example.ordermanagement.dto.customerdto.CustomerResponseDto;
import com.example.ordermanagement.exceptionhandler.*;
import com.example.ordermanagement.mapper.OrderMapper;
import com.example.ordermanagement.model.*;
import com.example.ordermanagement.dto.orderdto.OrderRequestDto;
import com.example.ordermanagement.dto.orderdto.OrderResponseDto;
import com.example.ordermanagement.dto.productdto.ProductResponseDto;
import com.example.ordermanagement.model.enums.DeliveryBoyStatus;
import com.example.ordermanagement.model.enums.OrderStatus;
import com.example.ordermanagement.model.enums.PaymentType;
import com.example.ordermanagement.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service layer responsible for handling all Order-related business logic.
 *
 * <p>
 * Responsibilities include:
 * <ul>
 *   <li>Placing orders from cart (single item or full cart)</li>
 *   <li>Validating product stock before order placement</li>
 *   <li>Assigning delivery agents when available</li>
 *   <li>Managing order lifecycle (PACKED → SHIPPED → DELIVERED)</li>
 *   <li>Handling order cancellation and stock restoration</li>
 * </ul>
 *
 * <p>
 * This service coordinates between {@link ProductService}, {@link CartService},
 * {@link CustomerService}, and {@link DeliveryBoyService}.
 *
 * <p>
 * Designed for high testability and full unit-test coverage.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final ProductService productService;
    private final OrderRepository orderRepo;
    private final DeliveryBoyService deliveryBoyService;
    private final MongoTemplate mongoTemplate;
    private final CartService cartService;
    private final CustomerService customerService;
    private final OrderMapper orderMapper;

    /** Mongo field constants */
    private static final String ORDER_ID = "orderId";
    private static final String ORDER_STATUS = "orderStatus";
    private static final String DELIVERY_BOY_ID = "deliveryBoyId";
    private static final String IS_DELETED = "isDeleted";


    /**
     * Validates whether requested quantity exceeds available stock.
     *
     * @param available available product quantity
     * @param requested requested quantity
     * @return true if quantity is invalid
     */
    boolean isQuantityInvalid(int available, int requested) {
        return available < 1 || available < requested;
    }

    /**
     * Checks if an order can be canceled based on current status.
     *
     * @param status current order status
     * @return true if cancellation is allowed
     */
    boolean canCancel(OrderStatus status) {
        return status != OrderStatus.PACKED && status != OrderStatus.DELIVERED && status != OrderStatus.CANCELLED;
    }

    /**
     * Places an order directly from the customer's cart.
     *
     * <p>
     * Supports:
     * <ul>
     *   <li>Buying all items in cart</li>
     *   <li>Buying a single item from cart</li>
     *   <li>Buying a product directly</li>
     * </ul>
     *
     * @param customerId customer identifier
     * @param buyAll whether to purchase entire cart
     * @param paymentType selected payment method
     * @return placed order response
     */
    public OrderResponseDto placeOrderFromCart(String customerId, boolean buyAll, PaymentType paymentType) {

        List<CartItem> orderItems = new ArrayList<>();

        if (buyAll) {
            // Scenario 1: Buy all items from cart
            Cart cart = cartService.getCart(customerId);

            // Cart validation
            if (cart.getItems().isEmpty()) {
                throw new InvalidArgumentException("Cart is empty");
            }

            cart.getItems().forEach(ci ->
                    orderItems.add(
                            new CartItem(
                                    ci.getProductId(),
                                    ci.getTitle(),
                                    ci.getPrice(),
                                    ci.getQuantity(),
                                    ci.getImageUrl()
                            )
                    )
            );
            cartService. clearCart(customerId);

        } else {
            // Scenario 2: Buy single item from cart when productId is null
            Cart cart = cartService.getCart(customerId);

            // Cart validation
            if (cart.getItems().isEmpty()) {
                throw new InvalidArgumentException("Cart is empty");
            }

            CartItem item = cart.getItems().stream()
                    .findFirst()
                    .orElseThrow(() ->
                            new InvalidArgumentException("Item not in cart")
                    );

            orderItems.add(item);
            cartService.removeFromCart(customerId, item.getProductId());

        }

        CustomerResponseDto customer =
                customerService.getCustomerById(customerId);

        OrderRequestDto request = new OrderRequestDto();
        request.setCustomerId(customerId);
        request.setCustomerName(customer.getName());
        request.setCustomerPhone(customer.getPhoneNumber());
        request.setItems(orderItems);
        request.setCustomerAddress(customer.getAddress());
        request.setPaymentType(paymentType);

        return placeAnOrder(request);
    }

    public OrderResponseDto placeOrderForOneItem(String customerId, String productId, Integer quantity, PaymentType paymentType) {
        List<CartItem> orderItems = new ArrayList<>();

        ProductResponseDto product = productService.getProductById(productId);
        CartItem cartItem = new CartItem();
        cartItem.setProductId(productId);
        cartItem.setTitle(product.getTitle());
        cartItem.setPrice(product.getPrice());
        cartItem.setQuantity(quantity);
        cartItem.setImageUrl(product.getImageUrl());

        orderItems.add(cartItem);

        CustomerResponseDto customer =
                customerService.getCustomerById(customerId);

        OrderRequestDto request = new OrderRequestDto();
        request.setCustomerId(customerId);
        request.setCustomerName(customer.getName());
        request.setCustomerPhone(customer.getPhoneNumber());
        request.setItems(orderItems);
        request.setCustomerAddress(customer.getAddress());
        request.setPaymentType(paymentType);

        return placeAnOrder(request);
    }

    /**
     * Core order placement logic.
     *
     * <p>
     * Steps:
     * <ol>
     *   <li>Validate stock</li>
     *   <li>Reduce stock</li>
     *   <li>Calculate total price</li>
     *   <li>Assign delivery agent or wait</li>
     * </ol>
     *
     * @param request order request payload
     * @return placed order response
     */
    public OrderResponseDto placeAnOrder(OrderRequestDto request) {
        log.info("Placing new order");

        validateStock(request.getItems());
        BigDecimal total = calculateTotalAndReduceStock(request.getItems());

        Order order = OrderMapper.toEntity(request);
        order.setOrderId(
                "ORD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase()
        );
        order.setTotalPrice(total);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.PLACED);

        orderRepo.save(order);

        log.info("Order saved with ID: {}", order.getOrderId());

        return OrderMapper.toResponse(getOrderById(order.getOrderId()));
    }

    /**
     * Validates stock availability for all cart items.
     *
     * @param items items to validate
     */
    public void validateStock(List<CartItem> items) {
        for (CartItem item : items) {
            ProductResponseDto product =
                    productService.getProductById(item.getProductId());

            if (isQuantityInvalid(product.getQuantity(), item.getQuantity())) {
                throw new QuantityNotAvailableException(
                        "Quantity of product not available"
                );
            }
        }
    }

    /**
     * Calculates total price and reduces stock atomically.
     *
     * @param items cart items
     * @return final order total (including shipping)
     */
    public BigDecimal calculateTotalAndReduceStock(List<CartItem> items) {
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : items) {
            ProductResponseDto product =
                    productService.getProductById(item.getProductId());

            productService.reduceStock(
                    item.getProductId(),
                    item.getQuantity()
            );

            total = total.add(
                    product.getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }

        // Flat shipping charge
        return total.add(BigDecimal.valueOf(20));
    }

    /**
     * Assigns delivery boy to order and marks him BUSY.
     */
    public Order setDeliveryBoyToOrder(String orderId, String boyId) {
        Order ord = getOrderById(orderId);

        if (ord.getOrderStatus() == OrderStatus.PACKED) {
            deliveryBoyService.setStatus(boyId, DeliveryBoyStatus.BUSY);
            return mongoTemplate.findAndModify(
                    Query.query(Criteria.where(ORDER_ID).is(orderId).and(ORDER_STATUS).is(OrderStatus.PACKED)),
                    new Update().set(DELIVERY_BOY_ID, boyId),
                    FindAndModifyOptions.options().returnNew(true),
                    Order.class
            );
        }
        return ord;
    }

    public Order updateStatus(String orderId, OrderStatus status) {
        return mongoTemplate.findAndModify(
                Query.query(Criteria.where(ORDER_ID).is(orderId)),
                new Update().set(ORDER_STATUS, status),
                FindAndModifyOptions.options().returnNew(true),
                Order.class
        );
    }

    public Order markPacked(String orderId) {
        Order order = getOrderById(orderId);

        if (order.getOrderStatus() == OrderStatus.PLACED) {
            return updateStatus(orderId, OrderStatus.PACKED);
        }
        throw new InvalidArgumentException("Invalid order status");
    }

    public Order markShipped(String orderId) {
        Order order = getOrderById(orderId);

        if (order.getOrderStatus() == OrderStatus.PACKED && order.getDeliveryBoyId() != null) {
            return updateStatus(orderId, OrderStatus.SHIPPED);
        }
        throw new InvalidArgumentException("Invalid status for shipping");
    }

    public Order markDelivered(String orderId) {
        Order order = getOrderById(orderId);

        if (order.getOrderStatus() == OrderStatus.SHIPPED) {
            Query query = Query.query(Criteria.where(ORDER_ID).is(orderId));
            Update update = new Update()
                    .set(ORDER_STATUS, OrderStatus.DELIVERED)
                    .set("deliveredAt", LocalDateTime.now());
            Order delivered = mongoTemplate.findAndModify(query, update, FindAndModifyOptions.options().returnNew(true), Order.class);
            handleDeliveryBoyRelease(order);
            return delivered;
        }
        throw new InvalidArgumentException("Invalid status for delivery");
    }

    public Order returnOrder(String orderId) {
        Order order = getOrderById(orderId);
        if (order.getOrderStatus() == OrderStatus.DELIVERED) {
            List<CartItem> items = order.getItems();
            for (CartItem item : items) {
                productService.restoreStock(item.getProductId(), item.getQuantity());
            }

            Query query = Query.query(Criteria.where(ORDER_ID).is(orderId).and(ORDER_STATUS).is(OrderStatus.DELIVERED));
            Update update = new Update().set(ORDER_STATUS, OrderStatus.RETURNED);
            return mongoTemplate.findAndModify(query, update, FindAndModifyOptions.options().returnNew(true), Order.class);
        }
        return order;
    }
    /**
     * Releases delivery agent after successful delivery.
     */
    public void handleDeliveryBoyRelease(Order order) {
        if (order.getDeliveryBoyId() == null) return;
        deliveryBoyService.setStatus(
                order.getDeliveryBoyId(),
                DeliveryBoyStatus.FREE
        );
    }

    public List<OrderResponseDto> getAllOrders() {
        return orderRepo.findAllOrders();
    }

    public Map<String, String> deleteOrderById(String orderId) {
        Order updated = mongoTemplate.findAndModify(
                Query.query(
                        Criteria.where(ORDER_ID)
                                .is(orderId)
                                .and(IS_DELETED)
                                .is(false)
                ),
                new Update().set(IS_DELETED, true),
                FindAndModifyOptions.options().returnNew(true),
                Order.class
        );

        if (updated == null) {
            throw new OrderNotFoundException("Order Not Found");
        }

        return Map.of("message", "Successfully Deleted Order Details");
    }

    public Order cancelOrder(String orderId) {
        Order order = getOrderById(orderId);

        if (!canCancel(order.getOrderStatus())) {
            throw new OrderAlreadyCancelledException("Cannot cancel");
        }

        updateStatus(orderId, OrderStatus.CANCELLED);

        // Restore stock
        for (CartItem item : order.getItems()) {
            productService.restoreStock(
                    item.getProductId(),
                    item.getQuantity()
            );
        }

        handleDeliveryBoyRelease(order);
        return getOrderById(orderId);
    }

    public Order getOrderById(String orderId) {
        return orderRepo.findOrderById(orderId)
                .orElseThrow(() ->
                        new OrderNotFoundException("Order Not Found")
                );
    }

    public List<Order> getOrdersByCustomerId(String customerId) {
        return orderRepo.findOrdersByCustomerId(customerId);
    }

    public List<OrderResponseDto> assignedDeliveryBoy(String deliveryBoyId) {
        List<OrderResponseDto> orders =
                orderRepo.findOrdersByDeliveryBoyId(deliveryBoyId);

        if (orders.isEmpty()) {
            throw new OrderNotFoundException("Order Not Found");
        }
        return orders;
    }
}
