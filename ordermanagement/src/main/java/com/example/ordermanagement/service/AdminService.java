/**
 * -----------------------------------------------------------------------------
 * Copyright (c) 2025 Phenom
 * &copy; 2025 Online Grocery Delivery System
 * All rights reserved.
 * This file is part of Online Grocery Delivery System
 * Unauthorized copying, modification, or distribution of this file,
 * via any medium is strictly prohibited.
 * Author : Naveen
 * Created on : 21.01.2026
 * -----------------------------------------------------------------------------
 */

package com.example.ordermanagement.service;

import com.example.ordermanagement.exceptionhandler.InvalidArgumentException;
import com.example.ordermanagement.mapper.AdminMapper;
import com.example.ordermanagement.model.Admin;
import com.example.ordermanagement.dto.admindto.AdminRequestDto;
import com.example.ordermanagement.dto.admindto.AdminResponseDto;
import com.example.ordermanagement.model.enums.Role;
import com.example.ordermanagement.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class responsible for managing Admin-related operations.
 *
 * <p>
 * This service handles:
 * <ul>
 *   <li>Creating new admins</li>
 *   <li>Fetching admins by ID or email</li>
 *   <li>Fetching all active admins</li>
 * </ul>
 *
 * <p>
 * All delete operations are implemented as <b>soft deletes</b>
 * using the {@code isDeleted} flag.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminMapper adminMapper;

    /**
     * Creates and persists a new admin.
     *
     * <p>
     * Generates a unique admin ID and maps the request DTO
     * to an Admin entity before saving.
     * </p>
     *
     * @param adminReq request object containing admin details
     * @return created admin response
     */
    public AdminResponseDto addAdmin(AdminRequestDto adminReq) {
        log.info("Adding new admin");
        log.debug("Admin request data received");

        // Check if email already exists
        Optional<Admin> existingAdmin = adminRepository.findByEmailAndIsDeletedFalse(adminReq.getEmail());
        if (existingAdmin.isPresent()) {
            throw new InvalidArgumentException("Email already exists");
        }

        Admin admin = new Admin();
        admin.setName(adminReq.getName());
        admin.setEmail(adminReq.getEmail());
        admin.setPhoneNumber(adminReq.getPhoneNumber());
        admin.setAddress(adminReq.getAddress());

        // Generate unique admin ID
        admin.setAdminId(
                "ADM-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 5)
                        .toUpperCase()
        );

        // Encode password
        admin.setPassword(passwordEncoder.encode(adminReq.getPassword()));
        admin.setRole(Role.ADMIN);

        adminRepository.save(admin);

        log.info("Admin saved successfully with ID: {}", admin.getAdminId());
        return AdminMapper.toResponse(admin);
    }

    /**
     * Fetches all active admins.
     *
     * @return list of admin response DTOs
     */
    public List<Admin> getAllAdmins() {
        log.info("Fetching all admins");

        List<Admin> admins = adminRepository.findAll().stream()
                .filter(admin -> !admin.isDeleted())
                .toList();

        log.info("Fetched {} admins", admins.size());
        return admins;
    }

    /**
     * Finds an admin by email.
     *
     * @param email admin's email
     * @return admin response DTO if found
     */
    public Optional<AdminResponseDto> getAdminByEmail(String email) {
        log.info("Fetching admin by email: {}", email);

        Optional<Admin> adminOpt = adminRepository.findByEmailAndIsDeletedFalse(email);
        return adminOpt.map(AdminMapper::toResponse);
    }

}