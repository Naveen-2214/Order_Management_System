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

import com.example.ordermanagement.exceptionhandler.AgentNotFoundException;
import com.example.ordermanagement.exceptionhandler.CustomerNotFoundException;
import com.example.ordermanagement.exceptionhandler.DeliveryBoyNotFoundException;
import com.example.ordermanagement.exceptionhandler.InvalidArgumentException;
import com.example.ordermanagement.mapper.DeliveryBoyMapper;
import com.example.ordermanagement.model.DeliveryBoy;
import com.example.ordermanagement.dto.deliveryboydto.DeliveryBoyRequestDto;
import com.example.ordermanagement.dto.deliveryboydto.DeliveryBoyResponseDto;
import com.example.ordermanagement.model.enums.DeliveryBoyStatus;
import com.example.ordermanagement.repository.DeliveryBoyRepository;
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
 * Service class responsible for managing Delivery Agent (DeliveryBoy) operations.
 *
 * <p>
 * This service handles:
 * <ul>
 *   <li>Adding new delivery agents</li>
 *   <li>Fetching delivery agents (all, active, by ID, by email)</li>
 *   <li>Updating delivery agent details</li>
 *   <li>Activating / deactivating delivery agents</li>
 *   <li>Managing delivery agent availability (FREE / BUSY)</li>
 *   <li>Auto-acquiring free delivery agents for order assignment</li>
 * </ul>
 *
 * <p>
 * Delivery agents are not hard-deleted. Instead, their availability
 * and active state are controlled via flags.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DeliveryBoyService {

    private final DeliveryBoyRepository deliveryBoyRepository;
    private final MongoTemplate mongoTemplate;
    private final PasswordEncoder passwordEncoder;
    private final DeliveryBoyMapper deliveryBoyMapper;

    /** MongoDB field name representing active/inactive state */
    private static final String IS_ACTIVE = "isActive";

    /** MongoDB field name for delivery boy ID */
    private static final String DELIVERY_BOY_ID = "deliveryBoyId";

    /** MongoDB field name for delivery boy status */
    private static final String DELIVERY_BOY_STATUS = "deliveryBoyStatus";

    /**
     * Adds a new delivery agent.
     *
     * <p>
     * Generates a unique delivery agent ID and persists the agent.
     * </p>
     *
     * @param deliveryBoyReq request containing delivery agent details
     * @return created delivery agent response
     */
    public DeliveryBoyResponseDto addDeliveryAgent(DeliveryBoyRequestDto deliveryBoyReq) {
        log.info("Adding new delivery agent");
        log.debug("Delivery agent request received");

        List<DeliveryBoyResponseDto> deliveryBoyResponseDtoList = getAllDeliveryAgents();

        if (deliveryBoyResponseDtoList.isEmpty()) {
            DeliveryBoy deliveryBoy = DeliveryBoyMapper.toEntity(deliveryBoyReq);

            // Generate unique delivery agent ID
            deliveryBoy.setDeliveryBoyId(
                    "BOY-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase()
            );

            // Encode password
            deliveryBoy.setPassword(passwordEncoder.encode(deliveryBoy.getPassword()));
            deliveryBoy.setRole("DELIVERY_AGENT");

            deliveryBoyRepository.save(deliveryBoy);

            log.info("Delivery agent saved successfully with ID: {}",
                    deliveryBoy.getDeliveryBoyId());

            return DeliveryBoyMapper.toResponse(deliveryBoy);
        } else {
            for (DeliveryBoyResponseDto deliveryBoy : deliveryBoyResponseDtoList) {
                if (deliveryBoy.getEmail().equals(deliveryBoyReq.getEmail())) {
                    throw new InvalidArgumentException("Email already exists");
                }
            }
            DeliveryBoy deliveryBoy = DeliveryBoyMapper.toEntity(deliveryBoyReq);

            // Generate unique delivery agent ID
            deliveryBoy.setDeliveryBoyId(
                    "BOY-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase()
            );

            // Encode password
            deliveryBoy.setPassword(passwordEncoder.encode(deliveryBoy.getPassword()));
            deliveryBoy.setRole("DELIVERY_AGENT");

            deliveryBoyRepository.save(deliveryBoy);

            log.info("Delivery agent saved successfully with ID: {}",
                    deliveryBoy.getDeliveryBoyId());

            return DeliveryBoyMapper.toResponse(deliveryBoy);
        }
    }

    /**
     * Fetches all delivery agents.
     *
     * @return list of delivery agent response DTOs
     */
    public List<DeliveryBoyResponseDto> getAllDeliveryAgents() {
        log.info("Fetching all delivery agents");

        List<DeliveryBoyResponseDto> agents =
                deliveryBoyRepository.findAllAgents();

        log.info("Fetched {} delivery agents", agents.size());
        return agents;
    }

    /**
     * Fetches a delivery agent by delivery boy ID.
     *
     * @param deliveryBoyId unique delivery agent identifier
     * @return delivery agent response
     * @throws CustomerNotFoundException if agent does not exist
     */
    public DeliveryBoyResponseDto getDeliveryBoyById(String deliveryBoyId) {
        log.info("Fetching delivery agent with ID: {}", deliveryBoyId);

        DeliveryBoyResponseDto response =
                deliveryBoyRepository.findDeliveryBoyById(deliveryBoyId);

        if (response == null) {
            log.warn("Delivery agent not found with ID: {}", deliveryBoyId);
            throw new CustomerNotFoundException("Delivery Boy not found");
        }

        log.info("Delivery agent found with ID: {}", deliveryBoyId);
        return response;
    }

    /**
     * Fetches a delivery agent by email.
     *
     * @param email delivery agent email
     * @return delivery agent response DTO
     */
    public DeliveryBoyResponseDto getDeliveryBoyByEmail(String email) {
        log.info("Fetching delivery boy by email: {}", email);
        return deliveryBoyRepository.findDeliveryBoyByEmail(email).orElseThrow(() -> new AgentNotFoundException("Agent Not Found"));
    }

    /**
     * Fetches all active delivery agents.
     *
     * @return list of active delivery agents
     */
    public List<DeliveryBoyResponseDto> getActiveDeliveryAgents() {
        log.info("Fetching active delivery agents");

        List<DeliveryBoyResponseDto> agents =
                deliveryBoyRepository.findActiveAgents();

        log.info("Fetched {} active delivery agents", agents.size());
        return agents;
    }

    /**
     * Updates delivery agent details partially.
     *
     * <p>
     * Only non-null fields from {@link DeliveryBoyRequestDto}
     * are updated.
     * </p>
     *
     * @param deliveryBoyId delivery agent identifier
     * @param updateDetails fields to update
     * @return updated delivery agent response
     *
     * @throws InvalidArgumentException if no fields are provided
     * @throws CustomerNotFoundException if agent does not exist
     */
    public DeliveryBoyResponseDto changeDeliveryBoyDetails(String deliveryBoyId, DeliveryBoyRequestDto updateDetails) {

        log.info("Updating delivery agent details for ID: {}", deliveryBoyId);

        List<DeliveryBoyResponseDto> agents = getAllDeliveryAgents();

        for (DeliveryBoyResponseDto agent : agents) {
            if (agent.getEmail().equals(updateDetails.getEmail()) && !agent.getDeliveryBoyId().equals(deliveryBoyId)) {
                throw new InvalidArgumentException("Email already exists");
            }
        }
        Query query = new Query(
                Criteria.where(DELIVERY_BOY_ID)
                        .is(deliveryBoyId)
        );

        Update update = new Update().set("name", updateDetails.getName()).set("email", updateDetails.getEmail()).set("address", updateDetails.getAddress()).set("phoneNumber", updateDetails.getPhoneNumber());
        if (updateDetails.getPassword() != null && !updateDetails.getPassword().isEmpty()) {
            update.set("password", passwordEncoder.encode(updateDetails.getPassword()));
        }

        DeliveryBoy deliveryBoy = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                DeliveryBoy.class
        );

        if (deliveryBoy == null) {
            log.error("Delivery agent not found or inactive: {}", deliveryBoyId);
            throw new CustomerNotFoundException("Delivery Boy not found");
        }

        log.info("Delivery agent updated successfully with ID: {}", deliveryBoyId);
        return DeliveryBoyMapper.toResponse(deliveryBoy);
    }

    /**
     * Toggles delivery agent active/inactive status.
     *
     * <p>
     * If agent is active → sets inactive.
     * If agent is inactive → sets active.
     * </p>
     *
     * @param deliveryBoyId delivery agent identifier
     * @return confirmation message
     * @throws DeliveryBoyNotFoundException if agent does not exist
     */
    public Map<String, String> changeDeliveryBoyToActiveOrInActive(String deliveryBoyId) {
        log.info("Toggling delivery agent active status for ID: {}", deliveryBoyId);

        DeliveryBoyResponseDto deliveryBoy = getDeliveryBoyById(deliveryBoyId);

        Query query = new Query(
                Criteria.where(DELIVERY_BOY_ID).is(deliveryBoyId)
        );

        Update update;

        if (deliveryBoy.isActive()) {
            update = new Update().set(IS_ACTIVE, false);
        } else {
            update = new Update().set(IS_ACTIVE, true);
        }

        mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                DeliveryBoy.class
        );

        String message = deliveryBoy.isActive()
                ? "Successfully Delivery Boy set to Inactive"
                : "Successfully Delivery Boy set to Active";

        Map<String, String> result = new HashMap<>();
        result.put("message", message);

        log.info(message + " for ID: {}", deliveryBoyId);
        return result;
    }

    /**
     * Updates the delivery agent status (FREE / BUSY).
     *
     * @param deliveryBoyId delivery agent identifier
     * @param status new delivery agent status
     * @throws DeliveryBoyNotFoundException if agent does not exist
     */
    public void setStatus(String deliveryBoyId, DeliveryBoyStatus status) {
        log.info("Updating delivery agent status. ID: {}, Status: {}",
                deliveryBoyId, status);

        Query q = new Query(
                Criteria.where(DELIVERY_BOY_ID).is(deliveryBoyId)
        );

        Update u = new Update().set(DELIVERY_BOY_STATUS, status);

        DeliveryBoy updated = mongoTemplate.findAndModify(
                q,
                u,
                FindAndModifyOptions.options().returnNew(true),
                DeliveryBoy.class
        );

        if (updated == null) {
            log.error("Failed to update status for delivery agent ID: {}", deliveryBoyId);
            throw new DeliveryBoyNotFoundException("Delivery Boy not found");
        }

        log.info("Delivery agent status updated to {} for ID: {}",
                status, deliveryBoyId);
    }

}

