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

import com.example.ordermanagement.dto.customerdto.CustomerRequestDto;
import com.example.ordermanagement.dto.customerdto.CustomerResponseDto;
import com.example.ordermanagement.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller responsible for managing Customer-related APIs.
 *
 * <p>
 * This controller provides endpoints to:
 * <ul>
 *   <li>Create a new customer</li>
 *   <li>Fetch all customers</li>
 *   <li>Fetch customer by ID</li>
 *   <li>Fetch customer by email</li>
 *   <li>Update customer details</li>
 *   <li>Soft-delete a customer</li>
 * </ul>
 *
 * <p>
 * All business logic is delegated to {@link CustomerService}.
 * Cross-origin requests are enabled for the frontend (React app).
 */
@RestController
@RequestMapping("/customer")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    /** Service layer for customer business logic */
    private final CustomerService customerService;

    /**
     * Creates a new customer.
     *
     * <p>
     * Validates the request payload using Jakarta Bean Validation.
     *
     * @param customerReq customer creation request payload
     * @return created customer details
     */
    @PostMapping
    public ResponseEntity<CustomerResponseDto> addCustomer(@Valid @RequestBody CustomerRequestDto customerReq) {

        log.debug("Customer request payload: {}", customerReq);

        CustomerResponseDto response =
                customerService.addCustomer(customerReq);

        log.info("Customer created successfully with ID: {}",
                response.getCustomerId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Fetches all customers.
     *
     * @return list of customers
     */
    @GetMapping
    public ResponseEntity<List<CustomerResponseDto>> getAllCustomers() {

        log.info("Request received to fetch all customers");

        List<CustomerResponseDto> response =
                customerService.getAllCustomers();

        log.info("Fetched {} customers", response.size());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Fetches a customer by customer ID.
     *
     * @param customerId unique customer identifier
     * @return customer details
     */
    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerResponseDto> getCustomerById(@PathVariable String customerId) {

        log.info("Request received to fetch customer with ID: {}",
                customerId);

        CustomerResponseDto response =
                customerService.getCustomerById(customerId);

        log.info("Customer found with ID: {}", customerId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Fetches a customer by email.
     *
     * @param email customer's email address
     * @return customer details
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<CustomerResponseDto> getCustomerByEmail(@PathVariable String email) {

        log.info("Request received to fetch customer with email: {}",
                email);

        CustomerResponseDto response =
                customerService.getCustomerByEmail(email);

        log.info("Customer found with email: {}", email);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Updates customer details.
     *
     * <p>
     * Supports partial updates (email, phone number, address).
     *
     * @param customerId customer identifier
     * @param updateDetails update request payload
     * @return updated customer details
     */
    @PatchMapping("/{customerId}")
    public ResponseEntity<CustomerResponseDto> changeCustomerDetails(@PathVariable String customerId, @Valid @RequestBody CustomerRequestDto updateDetails) {

        log.info("Request received to update customer with ID: {}",
                customerId);
        log.debug("Update request payload: {}", updateDetails);

        CustomerResponseDto response =
                customerService.changeCustomerDetails(
                        customerId,
                        updateDetails
                );

        log.info("Customer updated successfully with ID: {}",
                customerId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Soft-deletes a customer by ID.
     *
     * <p>
     * The customer is not removed from the database but marked as deleted.
     *
     * @param customerId customer identifier
     * @return deletion confirmation message
     */
    @DeleteMapping("/{customerId}")
    public ResponseEntity<Map<String, String>> deleteCustomer(@PathVariable String customerId) {

        log.info("Request received to delete customer with ID: {}",
                customerId);

        Map<String, String> response =
                customerService.deleteCustomer(customerId);

        log.info("Customer deleted successfully with ID: {}",
                customerId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
