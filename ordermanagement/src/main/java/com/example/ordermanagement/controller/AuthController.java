package com.example.ordermanagement.controller;

import com.example.ordermanagement.security.JwtUtil;
import com.example.ordermanagement.dto.admindto.AdminRequestDto;
import com.example.ordermanagement.dto.admindto.AdminResponseDto;
import com.example.ordermanagement.dto.customerdto.CustomerRequestDto;
import com.example.ordermanagement.dto.customerdto.CustomerResponseDto;
import com.example.ordermanagement.dto.deliveryboydto.DeliveryBoyRequestDto;
import com.example.ordermanagement.dto.deliveryboydto.DeliveryBoyResponseDto;
import com.example.ordermanagement.service.AdminService;
import com.example.ordermanagement.service.CustomerService;
import com.example.ordermanagement.service.DeliveryBoyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomerService customerService;
    private final DeliveryBoyService deliveryBoyService;
    private final AdminService adminService;
    private final JwtUtil jwtUtil;

    @PostMapping("/register/customer")
    public ResponseEntity<CustomerResponseDto> registerCustomer(@RequestBody CustomerRequestDto request) {
        log.info("Registering new customer with email: {}", request.getEmail());
        CustomerResponseDto response = customerService.addCustomer(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register/delivery-boy")
    public ResponseEntity<DeliveryBoyResponseDto> registerDeliveryBoy(@RequestBody DeliveryBoyRequestDto request) {
        log.info("Registering new delivery boy with email: {}", request.getEmail());
        DeliveryBoyResponseDto response = deliveryBoyService.addDeliveryAgent(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register/admin")
    public ResponseEntity<AdminResponseDto> registerAdmin(@RequestBody AdminRequestDto request) {
        log.info("Registering new admin with email: {}", request.getEmail());
        AdminResponseDto response = adminService.addAdmin(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String role = userDetails.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");

        String token = jwtUtil.generateToken(userDetails.getUsername(), role);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("role", role);

        if (role.equals("CUSTOMER")) {
            CustomerResponseDto user = customerService.getCustomerByEmail(email);
            response.put("user", user);
        } else if (role.equals("DELIVERY_AGENT")) {
            DeliveryBoyResponseDto user = deliveryBoyService.getDeliveryBoyByEmail(email);
            response.put("user", user);
        } else if (role.equals("ADMIN")) {
            Optional<AdminResponseDto> userOpt = adminService.getAdminByEmail(email);
            userOpt.ifPresent(adminResponseDto -> response.put("user", adminResponseDto));
        }

        return ResponseEntity.ok(response);
    }
}