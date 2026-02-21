/**
 * -----------------------------------------------------------------------------
 * Copyright (c) 2025 Phenom
 * &copy; 2025 Online Grocery Delivery System
 * All rights reserved.
 * This file is part of Online Grocery Delivery System
 * Unauthorized copying, modification, or distribution of this file,
 * via any medium is strictly prohibited.
 * Author : Naveen
 * Created on : 05.12.2025
 * -----------------------------------------------------------------------------
 */

package com.example.ordermanagement.service;

import com.example.ordermanagement.exceptionhandler.CustomerNotFoundException;
import com.example.ordermanagement.exceptionhandler.InvalidArgumentException;
import com.example.ordermanagement.mapper.CustomerMapper;
import com.example.ordermanagement.model.Customer;
import com.example.ordermanagement.dto.customerdto.CustomerRequestDto;
import com.example.ordermanagement.dto.customerdto.CustomerResponseDto;
import com.example.ordermanagement.model.enums.Role;
import com.example.ordermanagement.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service class responsible for managing Customer-related operations.
 *
 * <p>
 * This service handles:
 * <ul>
 *   <li>Creating new customers</li>
 *   <li>Fetching customers by ID or email</li>
 *   <li>Fetching all active customers</li>
 *   <li>Updating customer details partially</li>
 *   <li>Soft-deleting customers</li>
 * </ul>
 *
 * <p>
 * All delete operations are implemented as <b>soft deletes</b>
 * using the {@code isDeleted} flag.
 *
 * <p>
 * MongoDB {@link MongoTemplate} is used for partial updates
 * to avoid overwriting unchanged fields.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final MongoTemplate mongoTemplate;
    private final PasswordEncoder passwordEncoder;
    private final CustomerMapper customerMapper;
    /**
     * MongoDB field name for soft delete flag
     */
    private static final String IS_DELETED = "isDeleted";

    /**
     * MongoDB field name for customer identifier
     */
    private static final String CUSTOMER_ID = "customerId";

    /**
     * Creates and persists a new customer.
     *
     * <p>
     * Generates a unique customer ID and maps the request DTO
     * to a Customer entity before saving.
     * </p>
     *
     * @param customerReq request object containing customer details
     * @return created customer response
     */
    public CustomerResponseDto addCustomer(CustomerRequestDto customerReq) {
        log.info("Adding new customer");
        log.debug("Customer request data received");

        List<CustomerResponseDto> customers = getAllCustomers();

        if (customers.isEmpty()) {
            Customer customer = CustomerMapper.toEntity(customerReq);

            // Generate unique customer ID
            customer.setCustomerId(
                    "CUS-" + UUID.randomUUID()
                            .toString()
                            .substring(0, 5)
                            .toUpperCase()
            );

            // Encode password
            customer.setPassword(passwordEncoder.encode(customer.getPassword()));
            customer.setRole(Role.CUSTOMER);

            customerRepository.save(customer);

            log.info("Customer saved successfully with ID: {}", customer.getCustomerId());
            return CustomerMapper.toResponse(customer);
        } else {
            for (CustomerResponseDto customer : customers) {
                if (customer.getEmail().equals(customerReq.getEmail())) {
                    throw new InvalidArgumentException("Email already exists");
                }
            }
            Customer customer = CustomerMapper.toEntity(customerReq);

            // Generate unique customer ID
            customer.setCustomerId(
                    "CUS-" + UUID.randomUUID()
                            .toString()
                            .substring(0, 5)
                            .toUpperCase()
            );

            // Encode password
            customer.setPassword(passwordEncoder.encode(customer.getPassword()));
            customer.setRole(Role.CUSTOMER);

            customerRepository.save(customer);

            log.info("Customer saved successfully with ID: {}", customer.getCustomerId());
            return CustomerMapper.toResponse(customer);
        }
    }

    /**
     * Fetches all active customers.
     *
     * @return list of customer response DTOs
     */
    public List<CustomerResponseDto> getAllCustomers() {
        log.info("Fetching all customers");

        List<CustomerResponseDto> customers =
                customerRepository.findAllCustomers();

        log.info("Fetched {} customers", customers.size());
        return customers;
    }

    /**
     * Fetches a customer by customer ID.
     *
     * @param customerId unique customer identifier
     * @return customer response DTO
     * @throws CustomerNotFoundException if customer does not exist
     */
    public CustomerResponseDto getCustomerById(String customerId) {
        log.info("Fetching customer with ID: {}", customerId);

        return customerRepository.findCustomerById(customerId)
                .orElseThrow(() -> {
                    log.warn("Customer not found with ID: {}", customerId);
                    return new CustomerNotFoundException("Customer not found");
                });
    }

    /**
     * Fetches a customer by email address.
     *
     * @param email customer email
     * @return customer response DTO
     * @throws CustomerNotFoundException if customer does not exist
     */
    public CustomerResponseDto getCustomerByEmail(String email) {
        log.info("Fetching customer with email: {}", email);

        return customerRepository.findCustomerByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Customer not found with email: {}", email);
                    return new CustomerNotFoundException("User not found");
                });
    }

    /**
     * Partially updates customer details.
     *
     * <p>
     * Only non-null fields from {@link CustomerRequestDto}
     * are updated.
     * </p>
     *
     * @param customerId    customer identifier
     * @param updateDetails fields to update
     * @return updated customer response DTO
     * @throws InvalidArgumentException  if no fields are provided
     * @throws CustomerNotFoundException if customer does not exist
     */
    public CustomerResponseDto changeCustomerDetails(String customerId, CustomerRequestDto updateDetails) {

        log.info("Updating customer details for ID: {}", customerId);

        List<CustomerResponseDto> customers = getAllCustomers();

        for (CustomerResponseDto customer : customers) {
            if (customer.getEmail().equals(updateDetails.getEmail()) && !customer.getCustomerId().equals(customerId)) {
                throw new InvalidArgumentException("Email already exists");
            }
        }

        Query query = new Query(
                Criteria.where(CUSTOMER_ID)
                        .is(customerId)
                        .and(IS_DELETED)
                        .is(false)
        );

        Update update = new Update().set("name", updateDetails.getName()).set("email", updateDetails.getEmail()).set("address", updateDetails.getAddress()).set("phoneNumber", updateDetails.getPhoneNumber());
        if (updateDetails.getPassword() != null && !updateDetails.getPassword().isEmpty()) {
            update.set("password", passwordEncoder.encode(updateDetails.getPassword()));
        }

        Customer customer = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Customer.class
        );

        if (customer == null) {
            log.error("Customer not found or already deleted with ID: {}", customerId);
            throw new CustomerNotFoundException("Customer Not found");
        }

        log.info("Customer updated successfully with ID: {}", customerId);
        return CustomerMapper.toResponse(customer);
    }

    /**
     * Soft deletes a customer by setting {@code isDeleted = true}.
     *
     * @param customerId customer identifier
     * @return confirmation message
     * @throws CustomerNotFoundException if customer does not exist
     */
    public Map<String, String> deleteCustomer(String customerId) {
        log.info("Deleting customer with ID: {}", customerId);

        Query query = new Query(
                Criteria.where(CUSTOMER_ID)
                        .is(customerId)
                        .and(IS_DELETED)
                        .is(false)
        );

        Update update = new Update().set(IS_DELETED, true);

        Customer customer = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Customer.class
        );

        if (customer == null) {
            log.warn("Attempted to delete non-existing customer ID: {}", customerId);
            throw new CustomerNotFoundException("Customer not found");
        }

        log.info("Customer deleted successfully with ID: {}", customerId);

        Map<String, String> result = new HashMap<>();
        result.put("message", "Successfully Deleted Customer Details");
        return result;
    }
}

