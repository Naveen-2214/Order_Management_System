package com.example.ordermanagement.security;

import com.example.ordermanagement.dto.customerdto.CustomerResponseDto;
import com.example.ordermanagement.dto.deliveryboydto.DeliveryBoyResponseDto;
import com.example.ordermanagement.model.Admin;
import com.example.ordermanagement.repository.AdminRepository;
import com.example.ordermanagement.repository.CustomerRepository;
import com.example.ordermanagement.repository.DeliveryBoyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final CustomerRepository customerRepository;
    private final DeliveryBoyRepository deliveryBoyRepository;
    private final AdminRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Try to find in Admin first
        Optional<Admin> adminOpt = adminRepository.findByEmailAndIsDeletedFalse(email);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            return new User(
                    admin.getEmail(),
                    admin.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + admin.getRole()))
            );
        }

        // Try to find in Customer
        Optional<CustomerResponseDto> customerOpt = customerRepository.findCustomerByEmail(email);
        if (customerOpt.isPresent()) {
            CustomerResponseDto customer = customerOpt.get();
            return new User(
                    customer.getEmail(),
                    customer.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + customer.getRole()))
            );
        }

        // Try to find in DeliveryBoy
        Optional<DeliveryBoyResponseDto> deliveryBoyOpt = deliveryBoyRepository.findDeliveryBoyByEmail(email);
        if (deliveryBoyOpt.isPresent()) {
            DeliveryBoyResponseDto deliveryBoy = deliveryBoyOpt.get();
            return new User(
                    deliveryBoy.getEmail(),
                    deliveryBoy.getPassword(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + deliveryBoy.getRole()))
            );
        }

        throw new UsernameNotFoundException("User not found with email: " + email);
    }
}