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

import com.example.ordermanagement.dto.deliveryboydto.DeliveryBoyRequestDto;
import com.example.ordermanagement.dto.deliveryboydto.DeliveryBoyResponseDto;
import com.example.ordermanagement.service.DeliveryBoyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller responsible for managing Delivery Agent (DeliveryBoy) APIs.
 *
 * <p>
 * This controller exposes endpoints to:
 * <ul>
 *   <li>Add a new delivery agent</li>
 *   <li>Fetch all delivery agents</li>
 *   <li>Fetch active delivery agents</li>
 *   <li>Fetch delivery agent by ID</li>
 *   <li>Fetch delivery agent by email</li>
 *   <li>Update delivery agent details</li>
 *   <li>Activate / deactivate a delivery agent</li>
 * </ul>
 *
 * <p>
 * All business logic is handled in {@link DeliveryBoyService}.
 * CORS is enabled for frontend access.
 */
@RestController
@RequestMapping("/agent")
@RequiredArgsConstructor
@Slf4j
public class DeliveryBoyController {

    /** Service layer dependency */
    private final DeliveryBoyService deliveryBoyService;

    /**
     * Creates a new delivery agent.
     *
     * @param deliveryBoy delivery agent request payload
     * @return created delivery agent details
     */
    @PostMapping
    public ResponseEntity<DeliveryBoyResponseDto> addDeliveryAgent(@Valid @RequestBody DeliveryBoyRequestDto deliveryBoy) {

        log.info("Request received to add new delivery agent");
        log.debug("Delivery agent request payload received");

        DeliveryBoyResponseDto response =
                deliveryBoyService.addDeliveryAgent(deliveryBoy);

        log.info("Delivery agent created successfully with ID: {}",
                response.getDeliveryBoyId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Fetches all delivery agents.
     *
     * @return list of delivery agents
     */
    @GetMapping
    public ResponseEntity<List<DeliveryBoyResponseDto>> getAllDeliveryAgents() {

        log.info("Request received to fetch all delivery agents");

        List<DeliveryBoyResponseDto> response =
                deliveryBoyService.getAllDeliveryAgents();

        log.info("Fetched {} delivery agents", response.size());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Fetches only active delivery agents.
     *
     * @return list of active delivery agents
     */
    @GetMapping("/activeAgents")
    public ResponseEntity<List<DeliveryBoyResponseDto>> getActiveDeliveryAgents() {

        log.info("Request received to fetch active delivery agents");

        List<DeliveryBoyResponseDto> response =
                deliveryBoyService.getActiveDeliveryAgents();

        log.info("Fetched {} active delivery agents", response.size());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Fetches a delivery agent by ID.
     *
     * @param deliveryBoyId unique delivery agent identifier
     * @return delivery agent details
     */
    @GetMapping("/{deliveryBoyId}")
    public ResponseEntity<DeliveryBoyResponseDto> getDeliveryBoyById(@PathVariable String deliveryBoyId) {

        log.info("Request received to fetch delivery agent with ID: {}",
                deliveryBoyId);

        DeliveryBoyResponseDto response =
                deliveryBoyService.getDeliveryBoyById(deliveryBoyId);

        log.info("Delivery agent found with ID: {}", deliveryBoyId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Fetches a delivery agent by email.
     *
     * @param email delivery agent email
     * @return delivery agent details
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<DeliveryBoyResponseDto> getDeliveryBoyByEmail(@PathVariable String email) {

        log.info("Request received to fetch delivery agent by email: {}",
                email);

        DeliveryBoyResponseDto response =
                deliveryBoyService.getDeliveryBoyByEmail(email);

        log.info("Delivery agent found with email: {}", email);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Updates delivery agent details.
     *
     * <p>
     * Supports partial updates (name, phone number).
     *
     * @param deliveryBoyId delivery agent identifier
     * @param updateDetails update request payload
     * @return updated delivery agent details
     */
    @PatchMapping("/{deliveryBoyId}")
    public ResponseEntity<DeliveryBoyResponseDto> changeDeliveryBoyDetails(@PathVariable String deliveryBoyId, @Valid @RequestBody DeliveryBoyRequestDto updateDetails) {

        log.info("Request received to update delivery agent with ID: {}",
                deliveryBoyId);
        log.debug("Delivery agent update payload received");

        DeliveryBoyResponseDto response =
                deliveryBoyService.changeDeliveryBoyDetails(
                        deliveryBoyId,
                        updateDetails
                );

        log.info("Delivery agent updated successfully with ID: {}",
                deliveryBoyId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Activates or deactivates a delivery agent.
     *
     * <p>
     * This is a soft toggle operation.
     *
     * @param deliveryBoyId delivery agent identifier
     * @return status change confirmation message
     */
    @PatchMapping("/inactive/{deliveryBoyId}")
    public ResponseEntity<Map<String, String>> changeDeliveryBoyActiveOrInActive(@PathVariable String deliveryBoyId) {

        log.info("Request received to toggle active status for delivery agent with ID: {}",
                deliveryBoyId);

        Map<String, String> response =
                deliveryBoyService.changeDeliveryBoyToActiveOrInActive(deliveryBoyId);

        log.info("Delivery agent status toggled successfully for ID: {}",
                deliveryBoyId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
