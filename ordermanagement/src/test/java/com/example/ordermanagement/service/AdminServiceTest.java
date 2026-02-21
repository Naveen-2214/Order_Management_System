package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.admindto.AdminRequestDto;
import com.example.ordermanagement.dto.admindto.AdminResponseDto;
import com.example.ordermanagement.exceptionhandler.InvalidArgumentException;
import com.example.ordermanagement.mapper.AdminMapper;
import com.example.ordermanagement.model.Admin;
import com.example.ordermanagement.repository.AdminRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {
        @InjectMocks
        private AdminService adminService;

        @Mock
        private AdminRepository adminRepository;

        @Mock
        private PasswordEncoder passwordEncoder;

        // ---------------------------------------------
        // addAdmin - SUCCESS
        // ---------------------------------------------
        @Test
        void addAdmin_success() {

            AdminRequestDto request = new AdminRequestDto(
                    "Naveen",
                    "admin@gmail.com",
                    "9999999999",
                    "Hyd",
                    "pwd"
            );

            when(adminRepository.findByEmailAndIsDeletedFalse("admin@gmail.com"))
                    .thenReturn(Optional.empty());

            when(passwordEncoder.encode("pwd"))
                    .thenReturn("ENCODED");

            when(adminRepository.save(any(Admin.class)))
                    .thenAnswer(i -> i.getArgument(0));

            try (MockedStatic<AdminMapper> mapper =
                         Mockito.mockStatic(AdminMapper.class)) {

                mapper.when(() -> AdminMapper.toResponse(any()))
                        .thenReturn(new AdminResponseDto());

                AdminResponseDto response =
                        adminService.addAdmin(request);

                assertNotNull(response);

                verify(passwordEncoder).encode("pwd");
                verify(adminRepository).save(any(Admin.class));
            }
        }

        // ---------------------------------------------
        // addAdmin - DUPLICATE EMAIL
        // ---------------------------------------------
        @Test
        void addAdmin_duplicateEmail_throwException() {

            AdminRequestDto request = new AdminRequestDto(
                    "Naveen",
                    "admin@gmail.com",
                    "9999999999",
                    "Hyd",
                    "pwd"
            );

            when(adminRepository.findByEmailAndIsDeletedFalse("admin@gmail.com"))
                    .thenReturn(Optional.of(new Admin()));

            InvalidArgumentException ex =
                    assertThrows(
                            InvalidArgumentException.class,
                            () -> adminService.addAdmin(request)
                    );

            assertEquals("Email already exists", ex.getMessage());
            verify(adminRepository, never()).save(any());
        }

        // ---------------------------------------------
        // getAllAdmins - FILTER DELETED
        // ---------------------------------------------
        @Test
        void getAllAdmins_filtersDeletedAdmins() {

            Admin active = new Admin();
            active.setDeleted(false);

            Admin deleted = new Admin();
            deleted.setDeleted(true);

            when(adminRepository.findAll())
                    .thenReturn(List.of(active, deleted));

            List<Admin> result =
                    adminService.getAllAdmins();

            assertEquals(1, result.size());
            assertFalse(result.get(0).isDeleted());
        }

        // ---------------------------------------------
        // getAdminByEmail - FOUND
        // ---------------------------------------------
        @Test
        void getAdminByEmail_found() {

            Admin admin = new Admin();
            admin.setEmail("admin@gmail.com");

            when(adminRepository.findByEmailAndIsDeletedFalse("admin@gmail.com"))
                    .thenReturn(Optional.of(admin));

            try (MockedStatic<AdminMapper> mapper =
                         Mockito.mockStatic(AdminMapper.class)) {

                mapper.when(() -> AdminMapper.toResponse(admin))
                        .thenReturn(new AdminResponseDto());

                Optional<AdminResponseDto> result =
                        adminService.getAdminByEmail("admin@gmail.com");

                assertTrue(result.isPresent());
            }
        }

        // ---------------------------------------------
        // getAdminByEmail - NOT FOUND
        // ---------------------------------------------
        @Test
        void getAdminByEmail_notFound() {

            when(adminRepository.findByEmailAndIsDeletedFalse("admin@gmail.com"))
                    .thenReturn(Optional.empty());

            Optional<AdminResponseDto> result =
                    adminService.getAdminByEmail("admin@gmail.com");

            assertTrue(result.isEmpty());
        }


}
