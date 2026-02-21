package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.customerdto.CustomerRequestDto;
import com.example.ordermanagement.dto.customerdto.CustomerResponseDto;
import com.example.ordermanagement.exceptionhandler.CustomerNotFoundException;
import com.example.ordermanagement.exceptionhandler.InvalidArgumentException;
import com.example.ordermanagement.mapper.CustomerMapper;
import com.example.ordermanagement.model.Customer;
import com.example.ordermanagement.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CustomerService customerService;

    // ---------------------------------------------------
    // addCustomer()
    // ---------------------------------------------------

    @Test
    void addCustomer_noExistingCustomers_success() {

        // -------- GIVEN --------
        CustomerRequestDto request = new CustomerRequestDto(
                "Naveen",
                "naveen@gmail.com",
                "9999999999",
                "Hyd",
                "pwd"
        );

        // 🔥 CRITICAL FIX: spy the service
        CustomerService spyService = spy(customerService);

        // Force EMPTY customers list
        doReturn(Collections.emptyList())
                .when(spyService)
                .getAllCustomers();

        Customer entity = new Customer();
        entity.setCustomerId("CUS-ABCDE");
        entity.setEmail("naveen@gmail.com");
        entity.setPassword("pwd");

        try (MockedStatic<CustomerMapper> mapper = mockStatic(CustomerMapper.class)) {

            mapper.when(() -> CustomerMapper.toEntity(any()))
                    .thenReturn(entity);

            mapper.when(() -> CustomerMapper.toResponse(any()))
                    .thenReturn(new CustomerResponseDto());

            when(customerRepository.save(any(Customer.class)))
                    .thenReturn(entity);

            when(passwordEncoder.encode(anyString()))
                    .thenReturn("encodedPassword");

            // -------- WHEN --------
            CustomerResponseDto response =
                    spyService.addCustomer(request);

            // -------- THEN --------
            assertNotNull(response);

            verify(spyService).getAllCustomers();
            verify(customerRepository).save(any(Customer.class));
        }
    }

    // ----------------------------------
    // CASE 2: Duplicate email → exception
    // ----------------------------------
    @Test
    void addCustomer_existingCustomer_duplicateEmail_shouldThrow() {

        // -------- GIVEN --------
        CustomerRequestDto request = new CustomerRequestDto(
                "Naveen",
                "dup@gmail.com",
                "9999999999",
                "Hyd",
                "pwd"
        );

        CustomerResponseDto existing = new CustomerResponseDto();
        existing.setCustomerId("CUS-1");
        existing.setEmail("dup@gmail.com");

        // 🔥 CRITICAL FIX: use SPY
        CustomerService spyService = spy(customerService);

        doReturn(List.of(existing))
                .when(spyService)
                .getAllCustomers();

        // -------- WHEN + THEN --------
        InvalidArgumentException ex =
                assertThrows(
                        InvalidArgumentException.class,
                        () -> spyService.addCustomer(request)
                );

        assertEquals("Email already exists", ex.getMessage());

        verify(spyService).getAllCustomers();
        verify(customerRepository, never()).save(any());
    }

    // -----------------------------------
    // CASE 3: Existing customers, new email
    // -----------------------------------
    @Test
    void addCustomer_existingCustomers_uniqueEmail_success() {

        // -------- GIVEN --------
        CustomerRequestDto request = new CustomerRequestDto(
                "Naveen",
                "new@gmail.com",
                "9999999999",
                "Hyd",
                "pwd"
        );

        CustomerResponseDto existing = new CustomerResponseDto();
        existing.setCustomerId("CUS-1");
        existing.setEmail("old@gmail.com");

        // 🔥 CRITICAL FIX: spy the service
        CustomerService spyService = spy(customerService);

        doReturn(List.of(existing))
                .when(spyService)
                .getAllCustomers();

        Customer entity = new Customer();
        entity.setCustomerId("CUS-NEW");
        entity.setEmail("new@gmail.com");
        entity.setPassword("pwd");

        try (MockedStatic<CustomerMapper> mapper = mockStatic(CustomerMapper.class)) {

            mapper.when(() -> CustomerMapper.toEntity(request))
                    .thenReturn(entity);

            mapper.when(() -> CustomerMapper.toResponse(entity))
                    .thenReturn(new CustomerResponseDto());

            when(customerRepository.save(any(Customer.class)))
                    .thenReturn(entity);

            when(passwordEncoder.encode(anyString()))
                    .thenReturn("encodedPassword");

            // -------- WHEN --------
            CustomerResponseDto response =
                    spyService.addCustomer(request);

            // -------- THEN --------
            assertNotNull(response);

            verify(spyService).getAllCustomers();
            verify(customerRepository).save(any(Customer.class));
        }
    }

    // ---------------------------------------------------
    // getAllCustomers()
    // ---------------------------------------------------

    @Test
    void getAllCustomers_success() {

        when(customerRepository.findAllCustomers())
                .thenReturn(List.of(new CustomerResponseDto()));

        List<CustomerResponseDto> result =
                customerService.getAllCustomers();

        assertEquals(1, result.size());
    }

    // ---------------------------------------------------
    // getCustomerById()
    // ---------------------------------------------------

    @Test
    void getCustomerById_success() {

        CustomerResponseDto dto = new CustomerResponseDto();
        dto.setCustomerId("CUS-1");

        when(customerRepository.findCustomerById("CUS-1"))
                .thenReturn(Optional.of(dto));

        CustomerResponseDto result =
                customerService.getCustomerById("CUS-1");

        assertNotNull(result);
    }

    @Test
    void getCustomerById_notFound() {

        when(customerRepository.findCustomerById("CUS-X"))
                .thenReturn(Optional.empty());

        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.getCustomerById("CUS-X")
        );
    }

    // ---------------------------------------------------
    // getCustomerByEmail()
    // ---------------------------------------------------

    @Test
    void getCustomerByEmail_success() {

        CustomerResponseDto dto = new CustomerResponseDto();

        when(customerRepository.findCustomerByEmail("a@gmail.com"))
                .thenReturn(Optional.of(dto));

        assertNotNull(customerService.getCustomerByEmail("a@gmail.com"));
    }

    @Test
    void getCustomerByEmail_notFound() {

        when(customerRepository.findCustomerByEmail("x@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.getCustomerByEmail("x@gmail.com")
        );
    }

    // ---------------------------------------------------
    // changeCustomerDetails()
    // ---------------------------------------------------

    @Test
    void changeCustomerDetails_success() {

        // given
        CustomerRequestDto update =
                new CustomerRequestDto(
                        "New Name",
                        "new@gmail.com",
                        "9999999999",
                        "BLR",
                        "pwd"
                );

        CustomerResponseDto existing = new CustomerResponseDto();
        existing.setCustomerId("CUS-1");
        existing.setEmail("old@gmail.com");

        // 🔥 MUST spy – method under test calls getAllCustomers()
        CustomerService spyService = spy(customerService);

        doReturn(List.of(existing))
                .when(spyService)
                .getAllCustomers();

        Customer updatedEntity = new Customer();
        updatedEntity.setCustomerId("CUS-1");
        updatedEntity.setEmail("new@gmail.com");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Customer.class)
        )).thenReturn(updatedEntity);

        when(passwordEncoder.encode(anyString()))
                .thenReturn("encodedPassword");

        try (MockedStatic<CustomerMapper> mapper =
                     mockStatic(CustomerMapper.class)) {

            mapper.when(() -> CustomerMapper.toResponse(updatedEntity))
                    .thenReturn(new CustomerResponseDto());

            // when
            CustomerResponseDto response =
                    spyService.changeCustomerDetails("CUS-1", update);

            // then
            assertNotNull(response);
            verify(passwordEncoder).encode("pwd");
        }
    }

    @Test
    void changeCustomerDetails_success_withoutPassword() {

        // given
        CustomerRequestDto update =
                new CustomerRequestDto(
                        "New Name",
                        "new@gmail.com",
                        "9999999999",
                        "BLR",
                        null  // 🔥 NO password
                );

        CustomerResponseDto existing = new CustomerResponseDto();
        existing.setCustomerId("CUS-1");
        existing.setEmail("old@gmail.com");

        // 🔥 MUST spy – method under test calls getAllCustomers()
        CustomerService spyService = spy(customerService);

        doReturn(List.of(existing))
                .when(spyService)
                .getAllCustomers();

        Customer updatedEntity = new Customer();
        updatedEntity.setCustomerId("CUS-1");
        updatedEntity.setEmail("new@gmail.com");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Customer.class)
        )).thenReturn(updatedEntity);

        try (MockedStatic<CustomerMapper> mapper =
                     mockStatic(CustomerMapper.class)) {

            mapper.when(() -> CustomerMapper.toResponse(updatedEntity))
                    .thenReturn(new CustomerResponseDto());

            // when
            CustomerResponseDto response =
                    spyService.changeCustomerDetails("CUS-1", update);

            // then
            assertNotNull(response);
            // 🔥 password encoder should NOT be called
            verify(passwordEncoder, never()).encode(anyString());
        }
    }

    @Test
    void changeCustomerDetails_success_withEmptyPassword() {

        // given
        CustomerRequestDto update =
                new CustomerRequestDto(
                        "New Name",
                        "new@gmail.com",
                        "9999999999",
                        "BLR",
                        ""  // 🔥 EMPTY password
                );

        CustomerResponseDto existing = new CustomerResponseDto();
        existing.setCustomerId("CUS-1");
        existing.setEmail("old@gmail.com");

        // 🔥 MUST spy – method under test calls getAllCustomers()
        CustomerService spyService = spy(customerService);

        doReturn(List.of(existing))
                .when(spyService)
                .getAllCustomers();

        Customer updatedEntity = new Customer();
        updatedEntity.setCustomerId("CUS-1");
        updatedEntity.setEmail("new@gmail.com");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Customer.class)
        )).thenReturn(updatedEntity);

        try (MockedStatic<CustomerMapper> mapper =
                     mockStatic(CustomerMapper.class)) {

            mapper.when(() -> CustomerMapper.toResponse(updatedEntity))
                    .thenReturn(new CustomerResponseDto());

            // when
            CustomerResponseDto response =
                    spyService.changeCustomerDetails("CUS-1", update);

            // then
            assertNotNull(response);
            // 🔥 password encoder should NOT be called for empty password
            verify(passwordEncoder, never()).encode(anyString());
        }
    }

    /* -------------------------------------------------
       2️⃣ DUPLICATE EMAIL CASE
       ------------------------------------------------- */
    @Test
    void changeCustomerDetails_emailExists_shouldThrow() {

        // given
        CustomerRequestDto update =
                new CustomerRequestDto(
                        "New",
                        "dup@gmail.com",
                        null,
                        null,
                        null
                );

        CustomerResponseDto other = new CustomerResponseDto();
        other.setCustomerId("CUS-2");
        other.setEmail("dup@gmail.com");

        CustomerService spyService = spy(customerService);

        doReturn(List.of(other))
                .when(spyService)
                .getAllCustomers();

        // when + then
        InvalidArgumentException ex =
                assertThrows(
                        InvalidArgumentException.class,
                        () -> spyService.changeCustomerDetails("CUS-1", update)
                );

        assertEquals("Email already exists", ex.getMessage());

        verify(mongoTemplate, never())
                .findAndModify(any(), any(), any(), eq(Customer.class));
    }

    /* -------------------------------------------------
       3️⃣ CUSTOMER NOT FOUND CASE
       ------------------------------------------------- */
    @Test
    void changeCustomerDetails_notFound_shouldThrow() {

        // given
        CustomerRequestDto update =
                new CustomerRequestDto(
                        "Name",
                        "new@gmail.com",
                        "9999999999",
                        "Hyd",
                        "pwd"
                );

        CustomerService spyService = spy(customerService);

        doReturn(Collections.emptyList())
                .when(spyService)
                .getAllCustomers();

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Customer.class)
        )).thenReturn(null);

        // when + then
        CustomerNotFoundException ex =
                assertThrows(
                        CustomerNotFoundException.class,
                        () -> spyService.changeCustomerDetails("CUS-X", update)
                );

        assertEquals("Customer Not found", ex.getMessage());
    }

    @Test
    void changeCustomerDetails_duplicateEmail_otherCustomer_shouldThrow() {

        CustomerRequestDto update =
                new CustomerRequestDto(
                        "New",
                        "dup@gmail.com",
                        null,
                        null,
                        null
                );

        CustomerResponseDto existing = new CustomerResponseDto();
        existing.setCustomerId("CUS-2");
        existing.setEmail("dup@gmail.com");

        CustomerService spyService = spy(customerService);

        doReturn(List.of(existing))
                .when(spyService)
                .getAllCustomers();

        InvalidArgumentException ex =
                assertThrows(
                        InvalidArgumentException.class,
                        () -> spyService.changeCustomerDetails("CUS-1", update)
                );

        assertEquals("Email already exists", ex.getMessage());
    }

    @Test
    void changeCustomerDetails_sameEmail_sameCustomer_shouldPass() {

        CustomerRequestDto update =
                new CustomerRequestDto(
                        "Updated",
                        "same@gmail.com",
                        "9999999999",
                        "BLR",
                        "pwd"
                );

        CustomerResponseDto sameCustomer = new CustomerResponseDto();
        sameCustomer.setCustomerId("CUS-1");     // ✅ SAME ID
        sameCustomer.setEmail("same@gmail.com"); // ✅ SAME EMAIL

        CustomerService spyService = spy(customerService);

        doReturn(List.of(sameCustomer))
                .when(spyService)
                .getAllCustomers();

        Customer updated = new Customer();
        updated.setCustomerId("CUS-1");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Customer.class)
        )).thenReturn(updated);

        try (MockedStatic<CustomerMapper> mapper =
                     mockStatic(CustomerMapper.class)) {

            mapper.when(() -> CustomerMapper.toResponse(updated))
                    .thenReturn(new CustomerResponseDto());

            CustomerResponseDto response =
                    spyService.changeCustomerDetails("CUS-1", update);

            assertNotNull(response);
        }
    }

    @Test
    void changeCustomerDetails_customerNotFound_shouldThrow() {

        // -------- GIVEN --------
        CustomerService spyService = spy(customerService);

        // Sonar fix: create DTO outside lambda
        CustomerRequestDto updateDto = new CustomerRequestDto();

        // No customers exist
        doReturn(Collections.emptyList())
                .when(spyService)
                .getAllCustomers();

        // Mongo returns null → customer not found
        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Customer.class)
        )).thenReturn(null);

        // -------- WHEN + THEN --------
        assertThrows(
                CustomerNotFoundException.class,
                () -> spyService.changeCustomerDetails("CUS-X", updateDto)
        );
    }



    // ---------------------------------------------------
    // deleteCustomer()
    // ---------------------------------------------------

    @Test
    void deleteCustomer_success() {

        Customer deletedCustomer = new Customer();
        deletedCustomer.setCustomerId("CUS-1");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Customer.class)
        )).thenReturn(deletedCustomer);

        Map<String, String> result =
                customerService.deleteCustomer("CUS-1");

        assertNotNull(result);
        assertEquals(
                "Successfully Deleted Customer Details",
                result.get("message")
        );
        verify(mongoTemplate).findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Customer.class)
        );
    }

    @Test
    void deleteCustomer_notFound() {

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Customer.class)
        )).thenReturn(null);

        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.deleteCustomer("CUS-X")
        );
    }

    @Test
    void deleteCustomer_alreadyDeleted_notFound() {

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Customer.class)
        )).thenReturn(null);

        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.deleteCustomer("CUS-DEL")
        );
    }

    @Test
    void deleteCustomer_validateMessage() {

        Customer customer = new Customer();
        customer.setCustomerId("CUS-2");
        customer.setName("John");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Customer.class)
        )).thenReturn(customer);

        Map<String, String> result = customerService.deleteCustomer("CUS-2");

        assertNotNull(result);
        assertTrue(result.containsKey("message"));
        assertEquals("Successfully Deleted Customer Details", result.get("message"));
    }

    // ===================================================
    // ADDITIONAL COMPREHENSIVE TEST CASES FOR 100% COVERAGE
    // ===================================================

    @Test
    void getAllCustomers_emptyList() {

        when(customerRepository.findAllCustomers())
                .thenReturn(Collections.emptyList());

        List<CustomerResponseDto> result =
                customerService.getAllCustomers();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllCustomers_multipleCustomers() {

        CustomerResponseDto cust1 = new CustomerResponseDto();
        cust1.setCustomerId("CUS-1");
        cust1.setName("John");

        CustomerResponseDto cust2 = new CustomerResponseDto();
        cust2.setCustomerId("CUS-2");
        cust2.setName("Jane");

        when(customerRepository.findAllCustomers())
                .thenReturn(List.of(cust1, cust2));

        List<CustomerResponseDto> result =
                customerService.getAllCustomers();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(customerRepository).findAllCustomers();
    }

    @Test
    void getCustomerById_success_validateResponse() {

        CustomerResponseDto dto = new CustomerResponseDto();
        dto.setCustomerId("CUS-123");
        dto.setName("Naveen");
        dto.setEmail("naveen@gmail.com");

        when(customerRepository.findCustomerById("CUS-123"))
                .thenReturn(Optional.of(dto));

        CustomerResponseDto result =
                customerService.getCustomerById("CUS-123");

        assertNotNull(result);
        assertEquals("CUS-123", result.getCustomerId());
        assertEquals("Naveen", result.getName());
        assertEquals("naveen@gmail.com", result.getEmail());
        verify(customerRepository).findCustomerById("CUS-123");
    }

    @Test
    void getCustomerById_notFound_emptyOptional() {

        when(customerRepository.findCustomerById("CUS-NOTFOUND"))
                .thenReturn(Optional.empty());

        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.getCustomerById("CUS-NOTFOUND")
        );

        verify(customerRepository).findCustomerById("CUS-NOTFOUND");
    }

    @Test
    void getCustomerByEmail_success_validateResponse() {

        CustomerResponseDto dto = new CustomerResponseDto();
        dto.setCustomerId("CUS-1");
        dto.setEmail("test@example.com");
        dto.setName("Test User");

        when(customerRepository.findCustomerByEmail("test@example.com"))
                .thenReturn(Optional.of(dto));

        CustomerResponseDto result =
                customerService.getCustomerByEmail("test@example.com");

        assertNotNull(result);
        assertEquals("CUS-1", result.getCustomerId());
        assertEquals("test@example.com", result.getEmail());
        verify(customerRepository).findCustomerByEmail("test@example.com");
    }

    @Test
    void getCustomerByEmail_notFound_emptyOptional() {

        when(customerRepository.findCustomerByEmail("notfound@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.getCustomerByEmail("notfound@example.com")
        );

        verify(customerRepository).findCustomerByEmail("notfound@example.com");
    }

    @Test
    void addCustomer_noExistingCustomers_success_validateId() {

        CustomerRequestDto request = new CustomerRequestDto(
                "Alice",
                "alice@gmail.com",
                "8888888888",
                "Mumbai",
                "password123"
        );

        CustomerService spyService = spy(customerService);

        doReturn(Collections.emptyList())
                .when(spyService)
                .getAllCustomers();

        Customer entity = new Customer();
        entity.setCustomerId("CUS-NEW01");
        entity.setEmail("alice@gmail.com");
        entity.setPassword("password123");

        try (MockedStatic<CustomerMapper> mapper = mockStatic(CustomerMapper.class)) {

            mapper.when(() -> CustomerMapper.toEntity(any()))
                    .thenReturn(entity);

            mapper.when(() -> CustomerMapper.toResponse(any()))
                    .thenReturn(new CustomerResponseDto());

            when(customerRepository.save(any(Customer.class)))
                    .thenReturn(entity);

            when(passwordEncoder.encode(anyString()))
                    .thenReturn("encodedPassword123");

            CustomerResponseDto response = spyService.addCustomer(request);

            assertNotNull(response);
            assertNotNull(entity.getCustomerId());
            assertTrue(entity.getCustomerId().startsWith("CUS-"));
            verify(customerRepository).save(any(Customer.class));
            verify(passwordEncoder).encode("password123");
        }
    }

    @Test
    void addCustomer_multipleExistingCustomers_uniqueEmail_success() {

        CustomerRequestDto request = new CustomerRequestDto(
                "Bob",
                "bob@gmail.com",
                "7777777777",
                "Delhi",
                "pwd123"
        );

        CustomerResponseDto cust1 = new CustomerResponseDto();
        cust1.setCustomerId("CUS-1");
        cust1.setEmail("alice@gmail.com");

        CustomerResponseDto cust2 = new CustomerResponseDto();
        cust2.setCustomerId("CUS-2");
        cust2.setEmail("charlie@gmail.com");

        CustomerService spyService = spy(customerService);

        doReturn(List.of(cust1, cust2))
                .when(spyService)
                .getAllCustomers();

        Customer entity = new Customer();
        entity.setCustomerId("CUS-BOB");
        entity.setEmail("bob@gmail.com");
        entity.setPassword("pwd123");

        try (MockedStatic<CustomerMapper> mapper = mockStatic(CustomerMapper.class)) {

            mapper.when(() -> CustomerMapper.toEntity(any()))
                    .thenReturn(entity);

            mapper.when(() -> CustomerMapper.toResponse(any()))
                    .thenReturn(new CustomerResponseDto());

            when(customerRepository.save(any(Customer.class)))
                    .thenReturn(entity);

            when(passwordEncoder.encode("pwd123"))
                    .thenReturn("encodedPwd");

            CustomerResponseDto response = spyService.addCustomer(request);

            assertNotNull(response);
            verify(spyService).getAllCustomers();
            verify(customerRepository).save(any(Customer.class));
            verify(passwordEncoder).encode("pwd123");
        }
    }

    @Test
    void changeCustomerDetails_multipleExistingCustomers_noDuplicateEmail_success() {

        CustomerRequestDto update =
                new CustomerRequestDto(
                        "Updated Name",
                        "new@gmail.com",
                        "1111111111",
                        "Bangalore",
                        "newpwd"
                );

        CustomerResponseDto cust1 = new CustomerResponseDto();
        cust1.setCustomerId("CUS-1");
        cust1.setEmail("old@gmail.com");

        CustomerResponseDto cust2 = new CustomerResponseDto();
        cust2.setCustomerId("CUS-2");
        cust2.setEmail("other@gmail.com");

        CustomerService spyService = spy(customerService);

        doReturn(List.of(cust1, cust2))
                .when(spyService)
                .getAllCustomers();

        Customer updatedEntity = new Customer();
        updatedEntity.setCustomerId("CUS-1");
        updatedEntity.setEmail("new@gmail.com");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Customer.class)
        )).thenReturn(updatedEntity);

        when(passwordEncoder.encode(anyString()))
                .thenReturn("encodedNewPwd");

        try (MockedStatic<CustomerMapper> mapper =
                     mockStatic(CustomerMapper.class)) {

            mapper.when(() -> CustomerMapper.toResponse(updatedEntity))
                    .thenReturn(new CustomerResponseDto());

            CustomerResponseDto response =
                    spyService.changeCustomerDetails("CUS-1", update);

            assertNotNull(response);
            verify(passwordEncoder).encode("newpwd");
        }
    }
}
